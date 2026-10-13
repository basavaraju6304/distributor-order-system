package com.abc.order_management.security;

import com.abc.order_management.entity.Role;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "a-test-secret-that-is-at-least-32-characters-long";

    private final JwtService jwtService = new JwtService(SECRET, 3600000);

    @Test
    void tokenRoundTrip() {
        String token = jwtService.generateToken("hyd", Role.DISTRIBUTOR);
        System.out.println(token);
        assertTrue(jwtService.isValid(token));
        assertEquals("hyd", jwtService.extractUsername(token));
    }

    @Test
    void tamperedPayloadIsRejected() {
        String token = jwtService.generateToken("hyd", Role.DISTRIBUTOR);
        String[] parts = token.split("\\.");

        String fakePayload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"hyd\",\"role\":\"ADMIN\"}".getBytes(StandardCharsets.UTF_8));
        String forged = parts[0] + "." + fakePayload + "." + parts[2];

        assertFalse(jwtService.isValid(forged));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -1000);
        String token = shortLived.generateToken("hyd", Role.DISTRIBUTOR);
        assertFalse(shortLived.isValid(token));
    }
}