package dto.auth;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class AuthDtoTest {

    @Inject
    Validator validator;

    @Test
    void testRegisterRequestValidation() {
        // Valid request
        RegisterRequest validRequest = new RegisterRequest("testuser", "test@example.com", "password123");
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);
        assertTrue(violations.isEmpty());

        // Invalid username - too short
        RegisterRequest shortUsername = new RegisterRequest("ab", "test@example.com", "password123");
        violations = validator.validate(shortUsername);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Username must be between 3 and 50 characters")));

        // Invalid username - too long
        String longUsername = "a".repeat(51);
        RegisterRequest longUsernameRequest = new RegisterRequest(longUsername, "test@example.com", "password123");
        violations = validator.validate(longUsernameRequest);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Username must be between 3 and 50 characters")));

        // Invalid email
        RegisterRequest invalidEmail = new RegisterRequest("testuser", "invalid-email", "password123");
        violations = validator.validate(invalidEmail);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Email must be valid")));

        // Invalid password - too short
        RegisterRequest shortPassword = new RegisterRequest("testuser", "test@example.com", "12345");
        violations = validator.validate(shortPassword);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Password must be between 6 and 100 characters")));

        // Blank fields
        RegisterRequest blankUsername = new RegisterRequest("", "test@example.com", "password123");
        violations = validator.validate(blankUsername);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Username is required")));

        RegisterRequest blankEmail = new RegisterRequest("testuser", "", "password123");
        violations = validator.validate(blankEmail);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Email is required")));

        RegisterRequest blankPassword = new RegisterRequest("testuser", "test@example.com", "");
        violations = validator.validate(blankPassword);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Password is required")));
    }

    @Test
    void testLoginRequestValidation() {
        // Valid request
        LoginRequest validRequest = new LoginRequest("testuser", "password123");
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(validRequest);
        assertTrue(violations.isEmpty());

        // Blank username
        LoginRequest blankUsername = new LoginRequest("", "password123");
        violations = validator.validate(blankUsername);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Username is required")));

        // Blank password
        LoginRequest blankPassword = new LoginRequest("testuser", "");
        violations = validator.validate(blankPassword);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Password is required")));

        // Null values
        LoginRequest nullUsername = new LoginRequest(null, "password123");
        violations = validator.validate(nullUsername);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Username is required")));

        LoginRequest nullPassword = new LoginRequest("testuser", null);
        violations = validator.validate(nullPassword);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Password is required")));
    }

    @Test
    void testTokenRefreshRequestValidation() {
        // Valid request
        TokenRefreshRequest validRequest = new TokenRefreshRequest("valid-refresh-token");
        Set<ConstraintViolation<TokenRefreshRequest>> violations = validator.validate(validRequest);
        assertTrue(violations.isEmpty());

        // Blank refresh token
        TokenRefreshRequest blankToken = new TokenRefreshRequest("");
        violations = validator.validate(blankToken);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Refresh token is required")));

        // Null refresh token
        TokenRefreshRequest nullToken = new TokenRefreshRequest(null);
        violations = validator.validate(nullToken);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Refresh token is required")));
    }

    @Test
    void testAuthResponseCreation() {
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(1L, "testuser", "test@example.com");
        AuthResponse response = new AuthResponse("access-token", "refresh-token", 3600L, userInfo);

        assertEquals("access-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());
        assertEquals(userInfo, response.user());

        // Test convenience constructor
        AuthResponse response2 = new AuthResponse("access-token", "refresh-token", 3600L, userInfo);
        assertEquals("Bearer", response2.tokenType());
    }

    @Test
    void testTokenResponseCreation() {
        TokenResponse response = new TokenResponse("access-token", 3600L);

        assertEquals("access-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());

        // Test full constructor
        TokenResponse response2 = new TokenResponse("access-token", "Bearer", 3600L);
        assertEquals("access-token", response2.accessToken());
        assertEquals("Bearer", response2.tokenType());
        assertEquals(3600L, response2.expiresIn());
    }

    @Test
    void testUserInfoCreation() {
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(1L, "testuser", "test@example.com");

        assertEquals(1L, userInfo.id());
        assertEquals("testuser", userInfo.username());
        assertEquals("test@example.com", userInfo.email());
    }
}