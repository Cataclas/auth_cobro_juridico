package com.cobrojuridico.auth.infrastructure.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() {
        jwtTokenService = new JwtTokenService(
                "mySecretKey123456789012345678901234567890",
                3600000L,
                86400000L
        );
    }

    @Test
    void generateAccessToken_CreatesValidToken() {
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                List.of("USER"),
                List.of("users:read")
        );

        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtTokenService.validateToken(token));
    }

    @Test
    void generateRefreshToken_CreatesValidToken() {
        String token = jwtTokenService.generateRefreshToken("user123");

        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtTokenService.validateToken(token));
    }

    @Test
    void validateToken_ReturnsTrueForValidToken() {
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                List.of("USER"),
                List.of("users:read")
        );

        assertTrue(jwtTokenService.validateToken(token));
    }

    @Test
    void validateToken_ReturnsFalseForInvalidToken() {
        assertFalse(jwtTokenService.validateToken("invalid-token"));
        assertFalse(jwtTokenService.validateToken(null));
    }

    @Test
    void getUserIdFromToken_ReturnsCorrectUserId() {
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                List.of("USER"),
                List.of("users:read")
        );

        String userId = jwtTokenService.getUserIdFromToken(token);
        assertEquals("user123", userId);
    }

    @Test
    void getEmailFromToken_ReturnsCorrectEmail() {
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                List.of("USER"),
                List.of("users:read")
        );

        String email = jwtTokenService.getEmailFromToken(token);
        assertEquals("user@test.com", email);
    }

    @Test
    void getRolesFromToken_ReturnsCorrectRoles() {
        List<String> roles = List.of("USER", "ADMIN");
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                roles,
                List.of("users:read")
        );

        List<String> extractedRoles = jwtTokenService.getRolesFromToken(token);
        assertEquals(roles, extractedRoles);
    }

    @Test
    void getPermissionsFromToken_ReturnsCorrectPermissions() {
        List<String> permissions = List.of("users:read", "users:write");
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                List.of("USER"),
                permissions
        );

        List<String> extractedPermissions = jwtTokenService.getPermissionsFromToken(token);
        assertEquals(permissions, extractedPermissions);
    }

    @Test
    void isTokenExpired_ReturnsFalseForNewToken() {
        String token = jwtTokenService.generateAccessToken(
                "user123",
                "user@test.com",
                List.of("USER"),
                List.of("users:read")
        );

        assertFalse(jwtTokenService.isTokenExpired(token));
    }
}