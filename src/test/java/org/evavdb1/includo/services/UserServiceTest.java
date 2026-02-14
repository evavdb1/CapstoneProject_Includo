package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.exceptions.ValidationException;
import org.evavdb1.includo.exceptions.DuplicateResourceException;
import org.evavdb1.includo.repositories.UserRepository;
import org.evavdb1.includo.repositories.SchoolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService
 * Tests critical business logic for user management
 */

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock(lenient = true)
    private UserRepository userRepository;

    @Mock(lenient = true)
    private SchoolRepository schoolRepository;

    @Mock(lenient = true)
    private PasswordEncoder passwordEncoder;

    @Mock(lenient = true)
    private AuditService auditService;

    @InjectMocks
    private UserService userService;

    private User adminUser;
    private School school;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setRole(UserRole.ADMIN);
        adminUser.setActive(true);

        school = new School("School Zee");
        school.setId(1L);
    }

    @Test
    void validateCredentials_WithValidCredentials_ShouldReturnUser() {
        String username = "testuser";
        String rawPassword = "password123";
        String hashedPassword = "$2a$10$hash";

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashedPassword);
        user.setActive(true);

        when(userRepository.findByUsernameAndActiveTrue(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(user);

        Optional<User> result = userService.validateCredentials(username, rawPassword);

        assertTrue(result.isPresent());
        assertEquals(username, result.get().getUsername());
        verify(userRepository).save(any(User.class)); // lastLogin updated
        verify(auditService).logAction(any(), eq("LOGIN"), anyString(), anyString(), any());
    }

    @Test
    void validateCredentials_WithInvalidPassword_ShouldReturnEmpty() {
        String username = "testuser";
        String rawPassword = "wrongpassword";
        String hashedPassword = "$2a$10$hash";

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashedPassword);

        when(userRepository.findByUsernameAndActiveTrue(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(false);

        Optional<User> result = userService.validateCredentials(username, rawPassword);

        assertFalse(result.isPresent());
        verify(userRepository, never()).save(any());
    }

    @Test
    void validateCredentials_WithNonExistentUser_ShouldReturnEmpty() {
        when(userRepository.findByUsernameAndActiveTrue(anyString())).thenReturn(Optional.empty());

        Optional<User> result = userService.validateCredentials("nonexistent", "password");

        assertFalse(result.isPresent());
    }

    @Test
    void createUser_WithValidData_ShouldCreateUser() {
        String username = "newuser";
        String email = "new@test.com";
        String password = "password123";

        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(schoolRepository.findById(1L)).thenReturn(Optional.of(school));
        when(passwordEncoder.encode(password)).thenReturn("$2a$10$hash");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = userService.createUser(
                username, email, password,
                "First", "Last", UserRole.LEERKRACHT, 1L, adminUser
        );

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        assertEquals(email, result.getEmail());
        verify(userRepository).save(any(User.class));
        verify(auditService).logAction(any(), eq("CREATE_USER"), anyString(), anyString(), any());
    }

    @Test
    void createUser_WithDuplicateUsername_ShouldThrowException() {
        when(userRepository.existsByUsername("duplicate")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () ->
                userService.createUser(
                        "duplicate", "email@test.com", "password",
                        "First", "Last", UserRole.LEERKRACHT, 1L, adminUser
                )
        );
    }

    @Test
    void createUser_LeerkrachtWithoutSchool_ShouldThrowException() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        assertThrows(ValidationException.class, () ->
                userService.createUser(
                        "user", "email@test.com", "password",
                        "First", "Last", UserRole.LEERKRACHT, null, adminUser
                )
        );
    }

    @Test
    void isUsernameAvailable_WithAvailableUsername_ShouldReturnTrue() {
        when(userRepository.existsByUsername("available")).thenReturn(false);

        boolean result = userService.isUsernameAvailable("available");

        assertTrue(result);
    }

    @Test
    void isUsernameAvailable_WithTakenUsername_ShouldReturnFalse() {
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        boolean result = userService.isUsernameAvailable("taken");

        assertFalse(result);
    }
}