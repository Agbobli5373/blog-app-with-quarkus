package service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class JwtServiceTest {

    @Inject
    JwtService jwtService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.id = 1L;
        testUser.username = "testuser";
        testUser.email = "test@example.com";
        testUser.passwordHash = "hashedpassword";
        testUser.createdAt = LocalDateTime.now();
        testUser.updatedAt = LocalDateTime.now();
    }

    @Test
    void testGenerateToken() {
        String token = jwtService.generateToken(testUser);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    void testGenerateRefreshToken() {
        String refreshToken = jwtService.generateRefreshToken(testUser);

        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
        assertTrue(refreshToken.contains("."));
    }

    @Test
    void testValidateToken() {
        String token = jwtService.generateToken(testUser);

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void testValidateRefreshToken() {
        String refreshToken = jwtService.generateRefreshToken(testUser);

        assertTrue(jwtService.validateRefreshToken(refreshToken));
    }

    @Test
    void testExtractUsernameFromToken() {
        String token = jwtService.generateToken(testUser);

        String extractedUsername = jwtService.extractUsernameFromToken(token);
        assertEquals(testUser.username, extractedUsername);
    }

    @Test
    void testExtractUsernameFromRefreshToken() {
        String refreshToken = jwtService.generateRefreshToken(testUser);

        String extractedUsername = jwtService.extractUsernameFromRefreshToken(refreshToken);
        assertEquals(testUser.username, extractedUsername);
    }

    @Test
    void testExtractUserIdFromToken() {
        String token = jwtService.generateToken(testUser);

        Long extractedUserId = jwtService.extractUserIdFromToken(token);
        assertEquals(testUser.id, extractedUserId);
    }

    @Test
    void testTokenInvalidation() {
        String token = jwtService.generateToken(testUser);

        // Token should be valid initially
        assertTrue(jwtService.validateToken(token));
        assertFalse(jwtService.isTokenBlacklisted(token));

        // Invalidate the token
        jwtService.invalidateToken(token);

        // Token should now be invalid
        assertFalse(jwtService.validateToken(token));
        assertTrue(jwtService.isTokenBlacklisted(token));
    }

    @Test
    void testRefreshTokenInvalidation() {
        String refreshToken = jwtService.generateRefreshToken(testUser);

        // Refresh token should be valid initially
        assertTrue(jwtService.validateRefreshToken(refreshToken));
        assertFalse(jwtService.isTokenBlacklisted(refreshToken));

        // Invalidate the refresh token
        jwtService.invalidateRefreshToken(refreshToken);

        // Refresh token should now be invalid
        assertFalse(jwtService.validateRefreshToken(refreshToken));
        assertTrue(jwtService.isTokenBlacklisted(refreshToken));
    }

    @Test
    void testGetTokenType() {
        String accessToken = jwtService.generateToken(testUser);
        String refreshToken = jwtService.generateRefreshToken(testUser);

        assertEquals("access", jwtService.getTokenType(accessToken));
        assertEquals("refresh", jwtService.getTokenType(refreshToken));
    }

    @Test
    void testGetTokenExpiration() {
        String token = jwtService.generateToken(testUser);

        assertNotNull(jwtService.getTokenExpiration(token));
        assertTrue(jwtService.getTokenExpiration(token).isAfter(java.time.Instant.now()));
    }

    @Test
    void testGetTokenExpirationTime() {
        Long expirationTime = jwtService.getTokenExpirationTime();

        assertNotNull(expirationTime);
        assertTrue(expirationTime > 0);
        assertEquals(24 * 60 * 60, expirationTime); // 24 hours in seconds
    }

    @Test
    void testGetRefreshTokenExpirationTime() {
        Long expirationTime = jwtService.getRefreshTokenExpirationTime();

        assertNotNull(expirationTime);
        assertTrue(expirationTime > 0);
        assertEquals(7 * 24 * 60 * 60, expirationTime); // 7 days in seconds
    }

    @Test
    void testValidateInvalidToken() {
        String invalidToken = "invalid.token.here";

        assertFalse(jwtService.validateToken(invalidToken));
        assertFalse(jwtService.validateRefreshToken(invalidToken));
    }

    @Test
    void testExtractUsernameFromInvalidToken() {
        String invalidToken = "invalid.token.here";

        assertThrows(RuntimeException.class, () -> {
            jwtService.extractUsernameFromToken(invalidToken);
        });

        assertThrows(RuntimeException.class, () -> {
            jwtService.extractUsernameFromRefreshToken(invalidToken);
        });
    }

    @Test
    void testExtractUserIdFromInvalidToken() {
        String invalidToken = "invalid.token.here";

        assertThrows(RuntimeException.class, () -> {
            jwtService.extractUserIdFromToken(invalidToken);
        });
    }

    @Test
    void testInvalidateNullToken() {
        // Should not throw exception
        jwtService.invalidateToken(null);
        jwtService.invalidateToken("");
        jwtService.invalidateToken("   ");

        jwtService.invalidateRefreshToken(null);
        jwtService.invalidateRefreshToken("");
        jwtService.invalidateRefreshToken("   ");
    }

    @Test
    void testGetTokenTypeFromInvalidToken() {
        String invalidToken = "invalid.token.here";

        assertNull(jwtService.getTokenType(invalidToken));
    }

    @Test
    void testGetTokenExpirationFromInvalidToken() {
        String invalidToken = "invalid.token.here";

        assertNull(jwtService.getTokenExpiration(invalidToken));
    }
}