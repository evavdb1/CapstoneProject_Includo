package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.LoginRequest;
import org.evavdb1.includo.dto.response.AuthResponse;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.UnauthorizedException;
import org.evavdb1.includo.mappers.AuthMapper;
import org.evavdb1.includo.security.JwtUtil;
import org.evavdb1.includo.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

/**
 * Authentication Controller
 * Handles login, logout, and token validation
 */

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Login endpoint
     * POST /api/auth/login
     *
     * @param loginRequest Username and password
     * @return JWT token and user information
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Optional<User> userOpt = userService.validateCredentials(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );

        if (userOpt.isEmpty()) {
            throw new UnauthorizedException("Invalid username or password");
        }

        User user = userOpt.get();

        String token = jwtUtil.generateToken(user);

        AuthResponse response = AuthMapper.toAuthResponse(token, user);

        return ResponseEntity.ok(response);
    }

    /**
     * Logout endpoint
     * POST /api/auth/logout
     *
     * Note: JWT is stateless, so logout is client-side (delete token)
     * This endpoint is for audit logging purposes
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logged out successfully. Please delete your token.");
    }

    /**
     * Validate token endpoint
     * POST /api/auth/validate
     *
     * @param token JWT token to validate
     * @return Validation result
     */
    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestBody String token) {
        boolean isValid = jwtUtil.validateToken(token);
        return ResponseEntity.ok(isValid);
    }

    /**
     * Health check endpoint (public)
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth service is running");
    }
}