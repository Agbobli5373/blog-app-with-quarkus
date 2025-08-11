package service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class AuthServiceTest {

    @Inject
    AuthService authService;

    @Inject
    UserService userService;

    private String testUsername = "testuser";
    private String testEmail = "testuser@example.com";
    private String testPassword = "password123";

    @BeforeEach
    @Transactional
    public void setUp() {
        // Create a test user for authentication tests
        try {
            userService.createUser(testUsername, testEmail, testPassword);
        } catch (IllegalArgumentException e) {
            // User might already exist from previous tests
        }
    }

@Test
    public void testSuccessfulAuthentication() {
        AuthService.LoginResult result = authService.authenticate(testUsername, testPassword);

        assertTrue(result.success);
        assertNotNull(result.token);
        assertNotNull(result.refreshToken);
        assertNotNull(result.user);
        assertEquals(testUsername, result.user.username);
        assertEquals(testEmail, result.user.email);
        assertNull(result.errorMessage);
    }

    @Test
    public void testAuthenticationWithWrongPassword() {
        AuthService.LoginResult result = authService.authenticate(testUsername, "wrongpassword");

        assertFalse(result.success);
        assertNull(result.token);
        assertNull(result.refreshToken);
        assertNull(result.user);
        assertEquals("Invalid username or password", result.errorMessage);
    }

    @Test
    public void testAuthenticationWithNonExistentUser() {
        AuthService.LoginResult result = authService.authenticate("nonexistent", testPassword);

        assertFalse(result.success);
        assertNull(result.token);
        assertNull(result.refreshToken);
        assertNull(result.user);
        assertEquals("Invalid username or password", result.errorMessage);
    }

    @Test
    public void testAuthenticationWithEmptyUsername() {
        AuthService.LoginResult result = authService.authenticate("", testPassword);

        assertFalse(result.success);
        assertNull(result.token);
        assertNull(result.refreshToken);
        assertNull(result.user);
        assertEquals("Username is required", result.errorMessage);
    }

    @Test
    public void testAuthenticationWithNullUsername() {
        AuthService.LoginResult result = authService.authenticate(null, testPassword);

        assertFalse(result.success);
        assertNull(result.token);
        assertNull(result.refreshToken);
        assertNull(result.user);
        assertEquals("Username is required", result.errorMessage);
    }

    @Test
    public void testAuthenticationWithEmptyPassword() {
        AuthService.LoginResult result = authService.authenticate(testUsername, "");

        assertFalse(result.success);
        assertNull(result.token);
        assertNull(result.refreshToken);
        assertNull(result.user);
        assertEquals("Password is required", result.errorMessage);
    }

    @Test
    public void testAuthenticationWithNullPassword() {
        AuthService.LoginResult result = authService.authenticate(testUsername, null);

        assertFalse(result.success);
        assertNull(result.token);
        assertNull(result.refreshToken);
        assertNull(result.user);
        assertEquals("Password is required", result.errorMessage);
    }

    @Test
    public void testTokenGeneration() {
        AuthService.LoginResult result = authService.authenticate(testUsername, testPassword);

        assertTrue(result.success);
        assertNotNull(result.token);
        assertNotNull(result.refreshToken);
        
        // Tokens should be different
        assertNotEquals(result.token, result.refreshToken);
        
        // Tokens should be JWT format (3 parts separated by dots)
        String[] tokenParts = result.token.split("\\.");
        assertEquals(3, tokenParts.length);
        
        String[] refreshTokenParts = result.refreshToken.split("\\.");
        assertEquals(3, refreshTokenParts.length);
    }
}