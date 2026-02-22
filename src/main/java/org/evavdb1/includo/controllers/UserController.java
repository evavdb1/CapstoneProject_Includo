package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.ChangePasswordRequest;
import org.evavdb1.includo.dto.request.CreateUserRequest;
import org.evavdb1.includo.dto.request.UpdateUserRequest;
import org.evavdb1.includo.dto.response.UserResponse;
import org.evavdb1.includo.dto.response.UserSummaryDTO;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.UserMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * User Controller
 * Handles user management (ADMIN only)
 */

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Create user
     * POST /api/users
     *
     * Permissions: ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        User user = userService.createUser(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getFirstName(),
                request.getLastName(),
                request.getRole(),
                request.getSchoolId(),
                currentUser
        );

        UserResponse response = UserMapper.toResponse(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all active users
     * GET /api/users
     *
     * Permissions: ADMIN only
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<User> users = userService.getAllActiveUsers();

        List<UserResponse> responses = users.stream()
                .map(UserMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get user by ID
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        User user = userService.getUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", id));

        UserResponse response = UserMapper.toResponse(user);
        return ResponseEntity.ok(response);
    }

    /**
     * Get current user
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        UserResponse response = UserMapper.toResponse(currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Get users by role
     * GET /api/users/role/{role}
     *
     * Permissions: ADMIN only
     */
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getUsersByRole(@PathVariable UserRole role) {
        List<User> users = userService.getUsersByRole(role);

        List<UserResponse> responses = users.stream()
                .map(UserMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get users by school
     * GET /api/users/school/{schoolId}
     */
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<UserSummaryDTO>> getUsersBySchool(@PathVariable Long schoolId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();
        List<User> users = userService.getUsersBySchool(schoolId, currentUser);

        List<UserSummaryDTO> summaries = users.stream()
                .map(UserMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Get users without school assignment
     * GET /api/users/no-school
     *
     * Permissions: ADMIN only
     */
    @GetMapping("/no-school")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getUsersWithoutSchool() {
        List<User> users = userService.getUsersWithoutSchool();

        List<UserResponse> responses = users.stream()
                .map(UserMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Update user
     * PUT /api/users/{id}
     *
     * Permissions: ADMIN only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        User user = userService.updateUser(
                id,
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getRole(),
                request.getSchoolId(),
                currentUser
        );

        UserResponse response = UserMapper.toResponse(user);
        return ResponseEntity.ok(response);
    }

    /**
     * Change password
     * PUT /api/users/{id}/password
     *
     * Users can change their own password, ADMIN can change anyone's
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        userService.changePassword(
                id,
                request.getCurrentPassword(),
                request.getNewPassword(),
                currentUser
        );

        return ResponseEntity.ok().build();
    }

    /**
     * Deactivate user
     * DELETE /api/users/{id}
     *
     * Permissions: ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        userService.deactivateUser(id, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Reactivate user
     * PATCH /api/users/{id}/reactivate
     *
     * Permissions: ADMIN only
     */
    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> reactivateUser(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        userService.reactivateUser(id, currentUser);

        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserResponse response = UserMapper.toResponse(user);
        return ResponseEntity.ok(response);
    }

    /**
     * Check username availability
     * GET /api/users/check-username?username={username}
     */
    @GetMapping("/check-username")
    public ResponseEntity<Boolean> checkUsername(@RequestParam String username) {
        boolean available = userService.isUsernameAvailable(username);
        return ResponseEntity.ok(available);
    }

    /**
     * Check email availability
     * GET /api/users/check-email?email={email}
     */
    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {
        boolean available = userService.isEmailAvailable(email);
        return ResponseEntity.ok(available);
    }
}