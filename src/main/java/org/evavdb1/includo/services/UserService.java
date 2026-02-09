package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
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

    // ========== CREATE USER (ADMIN ONLY) ==========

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

        // Check permission
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can create users");
        }

        // Validate required fields
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("Username is required");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new RuntimeException("First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new RuntimeException("Last name is required");
        }
        if (role == null) {
            throw new RuntimeException("Role is required");
        }

        // Check uniqueness
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        // Validate school assignment based on role
        School school = null;
        if (role == UserRole.LEERKRACHT || role == UserRole.ZORGLEERKRACHT ||
                role == UserRole.DIRECTEUR || role == UserRole.SCHOOL) {
            // These roles MUST have a school
            if (schoolId == null) {
                throw new RuntimeException("School is required for role: " + role.getDisplayName());
            }
            school = schoolRepository.findById(schoolId)
                    .orElseThrow(() -> new RuntimeException("School not found"));
        } else {
            // ADMIN, LEERONDERSTEUNER, CLB should NOT have a school
            if (schoolId != null) {
                throw new RuntimeException("School should not be assigned for role: " + role.getDisplayName());
            }
        }

        // Create user
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(username, email, hashedPassword, firstName, lastName, role);
        user.setSchool(school);

        User savedUser = userRepository.save(user);

        // Audit log
        auditService.logAction(currentUser, "CREATE_USER",
                "Created user: " + username + " (Role: " + role.getDisplayName() + ")",
                "User", savedUser.getId());

        return savedUser;
    }

    // ========== UPDATE USER ==========

    /**
     * Update user information (ADMIN only)
     */
    public User updateUser(Long userId, String email, String firstName, String lastName,
                           UserRole role, Long schoolId, User currentUser) {

        // Check permission
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can update users");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check email uniqueness
        if (email != null && !email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        // Update fields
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

        // Update school assignment based on role
        if (role != null) {
            if (role == UserRole.LEERKRACHT || role == UserRole.ZORGLEERKRACHT ||
                    role == UserRole.DIRECTEUR || role == UserRole.SCHOOL) {
                // These roles MUST have a school
                if (schoolId == null) {
                    throw new RuntimeException("School is required for role: " + role.getDisplayName());
                }
                School school = schoolRepository.findById(schoolId)
                        .orElseThrow(() -> new RuntimeException("School not found"));
                user.setSchool(school);
            } else {
                // ADMIN, LEERONDERSTEUNER, CLB should NOT have a school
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
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check permission
        if (!currentUser.getId().equals(userId) && !currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Cannot change another user's password");
        }

        // If user is changing their own password, verify current password
        if (currentUser.getId().equals(userId)) {
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new RuntimeException("Current password is incorrect");
            }
        }

        // Validate new password
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("New password is required");
        }
        if (newPassword.length() < 8) {
            throw new RuntimeException("Password must be at least 8 characters");
        }

        // Update password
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
            throw new RuntimeException("Only ADMIN can reset passwords");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate temporary password
        String tempPassword = generateTemporaryPassword();
        String hashedPassword = passwordEncoder.encode(tempPassword);
        user.setPassword(hashedPassword);
        userRepository.save(user);

        auditService.logAction(currentUser, "RESET_PASSWORD",
                "Reset password for user: " + user.getUsername(), "User", user.getId());

        return tempPassword; // Return to admin to give to user
    }

    // ========== USER QUERIES ==========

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
        // Only ADMIN can view users in any school
        if (!currentUser.getRole().name().equals("ADMIN")) {
            // Others can only see users in their own school
            if (currentUser.getSchool() == null || !currentUser.getSchool().getId().equals(schoolId)) {
                throw new RuntimeException("Access denied");
            }
        }

        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found"));

        return userRepository.findBySchoolAndActiveTrue(school);
    }

    /**
     * Get users without school assignment
     */
    public List<User> getUsersWithoutSchool() {
        return userRepository.findBySchoolIsNull();
    }

    // ========== DEACTIVATE / REACTIVATE ==========

    /**
     * Deactivate user (soft delete - ADMIN only)
     */
    public void deactivateUser(Long userId, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can deactivate users");
        }

        // Cannot deactivate yourself
        if (currentUser.getId().equals(userId)) {
            throw new RuntimeException("Cannot deactivate your own account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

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
            throw new RuntimeException("Only ADMIN can reactivate users");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(true);
        userRepository.save(user);

        auditService.logAction(currentUser, "REACTIVATE_USER",
                "Reactivated user: " + user.getUsername(), "User", user.getId());
    }

    // ========== VALIDATION ==========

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

    // ========== INITIALIZATION ==========

    /**
     * Create initial ADMIN user (called on first startup)
     */
    public User createInitialAdmin(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Admin user already exists");
        }

        String hashedPassword = passwordEncoder.encode(password);
        User admin = new User(username, "admin@includo.be", hashedPassword,
                "Admin", "User", UserRole.ADMIN);

        return userRepository.save(admin);
    }

    // ========== HELPER METHODS ==========

    /**
     * Generate temporary password for password reset
     */
    private String generateTemporaryPassword() {
        // Simple temporary password generator
        // In production, use more secure method
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }
        return password.toString();
    }
}