package com.abc.order_management.security;

import com.abc.order_management.entity.Role;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-characters-long";

    private JwtService jwtService;

    // Runs before every test, so each test gets a fresh JwtService
    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 3600000L);
    }

    @Test
    void generateToken_thenExtractUsername_returnsSameUsername() {
        // Arrange + Act
        String token = jwtService.generateToken("ravi", Role.DISTRIBUTOR);
        String username = jwtService.extractUsername(token);

        // Assert
        assertEquals("ravi", username);
    }

    @Test
    void generateToken_containsRoleClaim() {
        String token = jwtService.generateToken("admin", Role.ADMIN);

        Claims claims = jwtService.parse(token);
        String role = claims.get("role", String.class);

        assertEquals("ADMIN", role);
    }

    @Test
    void isValid_withGoodToken_returnsTrue() {
        String token = jwtService.generateToken("ravi", Role.DISTRIBUTOR);

        assertTrue(jwtService.isValid(token));
    }

    @Test
    void isValid_withGarbageText_returnsFalse() {
        assertFalse(jwtService.isValid("this-is-not-a-token"));
    }

    @Test
    void isValid_withTokenSignedByAnotherSecret_returnsFalse() {
        // A different secret means a different signature (like a fake token)
        JwtService otherService =
                new JwtService("another-secret-key-with-at-least-32-characters!!", 3600000L);
        String fakeToken = otherService.generateToken("hacker", Role.ADMIN);

        assertFalse(jwtService.isValid(fakeToken));
    }

    @Test
    void isValid_withExpiredToken_returnsFalse() {
        // Expiry time is minus 1 second, so the token is already expired
        JwtService shortLivedService = new JwtService(SECRET, -1000L);
        String expiredToken = shortLivedService.generateToken("ravi", Role.DISTRIBUTOR);

        assertFalse(jwtService.isValid(expiredToken));
    }
}