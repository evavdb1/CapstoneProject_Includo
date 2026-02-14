package org.evavdb1.includo.security;

import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JwtUtil
 * Tests JWT token generation and validation
 */

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();

        ReflectionTestUtils.setField(jwtUtil, "secretKey",
                "ThisIsAVeryLongSecretKeyForHS512ThatMeetsThe512BitRequirement1234567890");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", 3600000L); // 1 hour

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(UserRole.LEERKRACHT);
    }

    @Test
    void generateToken_ShouldCreateValidToken() {
        String token = jwtUtil.generateToken(testUser);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.startsWith("eyJ"));
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        String token = jwtUtil.generateToken(testUser);

        String username = jwtUtil.extractUsername(token);

        assertEquals("testuser", username);
    }

    @Test
    void extractUserId_ShouldReturnCorrectUserId() {
        String token = jwtUtil.generateToken(testUser);

        Long userId = jwtUtil.extractUserId(token);

        assertEquals(1L, userId);
    }

    @Test
    void extractRole_ShouldReturnCorrectRole() {
        String token = jwtUtil.generateToken(testUser);

        String role = jwtUtil.extractRole(token);

        assertEquals("LEERKRACHT", role);
    }

    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtUtil.generateToken(testUser);

        boolean isValid = jwtUtil.validateToken(token, "testuser");

        assertTrue(isValid);
    }

    @Test
    void validateToken_WithWrongUsername_ShouldReturnFalse() {
        String token = jwtUtil.generateToken(testUser);

        boolean isValid = jwtUtil.validateToken(token, "wronguser");

        assertFalse(isValid);
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        String invalidToken = "invalid.token.here";

        boolean isValid = jwtUtil.validateToken(invalidToken, "testuser");

        assertFalse(isValid);
    }

    @Test
    void validateToken_WithExpiredToken_ShouldReturnFalse() {
        JwtUtil shortExpiryUtil = new JwtUtil();
        ReflectionTestUtils.setField(shortExpiryUtil, "secretKey",
                "MyVerySecretKeyForTestingThatIsAtLeast256BitsLongForHS512Algorithm");
        ReflectionTestUtils.setField(shortExpiryUtil, "jwtExpirationMs", -1000L); // Already expired

        String expiredToken = shortExpiryUtil.generateToken(testUser);

        boolean isValid = jwtUtil.validateToken(expiredToken, "testuser");

        assertFalse(isValid);
    }
}