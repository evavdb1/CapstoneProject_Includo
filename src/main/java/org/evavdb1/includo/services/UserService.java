package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.evavdb1.includo.exceptions.*;
import org.evavdb1.includo.repositories.SchoolRepository;
import org.evavdb1.includo.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for User management
 * Handles authentication, user creation, and school assignment
 */

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Autowired
    public UserService(UserRepository userRepository, SchoolRepository schoolRepository,
                       PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.schoolRepository = schoolRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    /**
     * Find user by username for authentication
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Find active user by username
     */
    public Optional<User> findActiveUserByUsername(String username) {
        return userRepository.findByUsernameAndActiveTrue(username);
    }

    /**
     * Validate password
     */
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * Update last login timestamp
     */
    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        }
    }


    /**
     * Create a new user
     * Frontend: form with username, email, password, name, role, school (if applicable)
     *
     * @param username - Unique username
     * @param email - Unique email
     * @param password - Plain text password (will be hashed)
     * @param firstName - First name
     * @param lastName - Last name
     * @param role - User role
     * @param schoolId - School ID (required for LEERKRACHT, ZORGLEERKRACHT, DIRECTEUR, SCHOOL)
     * @param currentUser - Must be ADMIN
     */
    public User createUser(String username, String email, String password, String firstName,
                           String lastName, UserRole role, Long schoolId, User currentUser) {


        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Only admin can create users");
        }

        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("username", "Username is required");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("email", "Email is required");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("password","Password is required");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("firstName","First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("lastName","Last name is required");
        }
        if (role == null) {
            throw new ValidationException("role","Role is required");
        }

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("User", "username", username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User","email", email);
        }

        School school = null;
        if (role == UserRole.LEERKRACHT || role == UserRole.ZORGLEERKRACHT ||
                role == UserRole.DIRECTEUR || role == UserRole.SCHOOL) {
            if (schoolId == null) {
                throw new ValidationException("schoolId", "School is required for role: " + role.getDisplayName());
            }
            school = schoolRepository.findById(schoolId)
                    .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));
        } else {
            if (schoolId != null) {
                throw new BusinessRuleException("School should not be assigned for role: " + role.getDisplayName());
            }
        }

        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(username, email, hashedPassword, firstName, lastName, role);
        user.setSchool(school);

        User savedUser = userRepository.save(user);

        auditService.logAction(currentUser, "CREATE_USER",
                "Created user: " + username + " (Role: " + role.getDisplayName() + ")",
                "User", savedUser.getId());

        return savedUser;
    }


    /**
     * Update user information (ADMIN only)
     */
    public User updateUser(Long userId, String email, String firstName, String lastName,
                           UserRole role, Long schoolId, User currentUser) {

        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Only admin can update users");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (email != null && !email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User", "email", email);
        }

        if (email != null && !email.trim().isEmpty()) {
            user.setEmail(email);
        }
        if (firstName != null && !firstName.trim().isEmpty()) {
            user.setFirstName(firstName);
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            user.setLastName(lastName);
        }
        if (role != null) {
            user.setRole(role);
        }

        if (role != null) {
            if (role == UserRole.LEERKRACHT || role == UserRole.ZORGLEERKRACHT ||
                    role == UserRole.DIRECTEUR || role == UserRole.SCHOOL) {

                if (schoolId == null) {
                    throw new ValidationException("schoolId", "School is required for role: " + role.getDisplayName());
                }
                School school = schoolRepository.findById(schoolId)
                        .orElseThrow(() -> new ResourceNotFoundException("School", "id",  schoolId));
                user.setSchool(school);
            } else {
                user.setSchool(null);
            }
        }

        User updatedUser = userRepository.save(user);

        auditService.logAction(currentUser, "UPDATE_USER",
                "Updated user: " + user.getUsername(), "User", user.getId());

        return updatedUser;
    }

    /**
     * Change user's password
     * Users can change their own password, ADMIN can change anyone's
     */
    public void changePassword(Long userId, String currentPassword, String newPassword, User currentUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!currentUser.getId().equals(userId) && !currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Cannot change another user's password");
        }

        if (currentUser.getId().equals(userId)) {
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new ValidationException("password", "Current password is incorrect");
            }
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new ValidationException("password", "New password is required");
        }
        if (newPassword.length() < 8) {
            throw new ValidationException("password", "Password must be at least 8 characters");
        }

        String hashedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedPassword);
        userRepository.save(user);

        auditService.logAction(currentUser, "CHANGE_PASSWORD",
                "Changed password for user: " + user.getUsername(), "User", user.getId());
    }

    /**
     * Reset user password (ADMIN only)
     */
    public String resetPassword(Long userId, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Only admin can reset passwords");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String tempPassword = generateTemporaryPassword();
        String hashedPassword = passwordEncoder.encode(tempPassword);
        user.setPassword(hashedPassword);
        userRepository.save(user);

        auditService.logAction(currentUser, "RESET_PASSWORD",
                "Reset password for user: " + user.getUsername(), "User", user.getId());

        return tempPassword;
    }


    /**
     * Get user by ID
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Get all active users
     */
    public List<User> getAllActiveUsers() {
        return userRepository.findByActiveTrue();
    }

    /**
     * Get all users (including inactive)
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get users by role
     */
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRoleAndActiveTrue(role);
    }

    /**
     * Get users by school
     * Frontend: show all staff in a school
     */
    public List<User> getUsersBySchool(Long schoolId, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            if (currentUser.getSchool() == null || !currentUser.getSchool().getId().equals(schoolId)) {
                throw new AccessDeniedException("Access denied");
            }
        }

        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", " id", schoolId));

        return userRepository.findBySchoolAndActiveTrue(school);
    }

    /**
     * Get users without school assignment
     */
    public List<User> getUsersWithoutSchool() {
        return userRepository.findBySchoolIsNull();
    }


    /**
     * Validate user credentials for login
     * Returns user if valid, empty if invalid
     * Updates lastLogin on successful validation
     */
    public Optional<User> validateCredentials(String username, String rawPassword) {
        Optional<User> userOpt = userRepository.findByUsernameAndActiveTrue(username);

        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            return Optional.empty();
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        auditService.logAction(user, "LOGIN", "User logged in", "User", user.getId());

        return Optional.of(user);
    }


    /**
     * Deactivate user (soft delete - ADMIN only)
     */
    public void deactivateUser(Long userId, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Only admin can deactivate users");
        }

        if (currentUser.getId().equals(userId)) {
            throw new BusinessRuleException("Cannot deactivate your own account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setActive(false);
        userRepository.save(user);

        auditService.logAction(currentUser, "DEACTIVATE_USER",
                "Deactivated user: " + user.getUsername(), "User", user.getId());
    }

    /**
     * Reactivate user (ADMIN only)
     */
    public void reactivateUser(Long userId, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Only admin can reactivate users");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User",  "id", userId));

        user.setActive(true);
        userRepository.save(user);

        auditService.logAction(currentUser, "REACTIVATE_USER",
                "Reactivated user: " + user.getUsername(), "User", user.getId());
    }


    /**
     * Check if username is available
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Check if email is available
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }


    /**
     * Create initial ADMIN user (called on first startup)
     */
    public User createInitialAdmin(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Admin user already exists");
        }

        String hashedPassword = passwordEncoder.encode(password);
        User admin = new User(username, "admin@includo.be", hashedPassword,
                "Admin", "User", UserRole.ADMIN);

        return userRepository.save(admin);
    }


    /**
     * Generate temporary password for password reset
     */
    private String generateTemporaryPassword() {
        // temporary password generator. production needs more secure way
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }
        return password.toString();
    }
}