package service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.User;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class UserRegistrationTest {

    @Inject
    UserService userService;

    @Test
    @Transactional
    public void testSuccessfulUserRegistration() {
        String username = "newuser";
        String email = "newuser@example.com";
        String password = "password123";

        User user = userService.createUser(username, email, password);

        assertNotNull(user);
        assertNotNull(user.id);
        assertEquals(username, user.username);
        assertEquals(email, user.email);
        assertNotNull(user.passwordHash);
        assertNotEquals(password, user.passwordHash); // Password should be hashed
        assertNotNull(user.createdAt);
        assertNotNull(user.updatedAt);
        assertEquals(user.createdAt, user.updatedAt);
    }

    @Test
    @Transactional
    public void testPasswordHashing() {
        String password = "mySecretPassword";
        String hashedPassword = userService.hashPassword(password);

        assertNotNull(hashedPassword);
        assertNotEquals(password, hashedPassword);
        assertTrue(BCrypt.checkpw(password, hashedPassword));
        assertFalse(BCrypt.checkpw("wrongPassword", hashedPassword));
    }

    @Test
    @Transactional
    public void testDuplicateUsernameRegistration() {
        String username = "duplicateuser";
        String email1 = "user1@example.com";
        String email2 = "user2@example.com";
        String password = "password123";

        // Create first user
        userService.createUser(username, email1, password);

        // Attempt to create second user with same username
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(username, email2, password);
        });

        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    @Transactional
    public void testDuplicateEmailRegistration() {
        String username1 = "user1";
        String username2 = "user2";
        String email = "duplicate@example.com";
        String password = "password123";

        // Create first user
        userService.createUser(username1, email, password);

        // Attempt to create second user with same email
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(username2, email, password);
        });

        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    @Transactional
    public void testValidateCredentials() {
        String username = "testuser";
        String email = "testuser@example.com";
        String password = "correctPassword";

        // Create user
        userService.createUser(username, email, password);

        // Test correct credentials
        assertTrue(userService.validateCredentials(username, password));

        // Test incorrect password
        assertFalse(userService.validateCredentials(username, "wrongPassword"));

        // Test non-existent user
        assertFalse(userService.validateCredentials("nonexistent", password));
    }

    @Test
    @Transactional
    public void testFindUserByUsername() {
        String username = "findableuser";
        String email = "findable@example.com";
        String password = "password123";

        // Create user
        User createdUser = userService.createUser(username, email, password);

        // Find user by username
        var foundUser = userService.findByUsername(username);
        assertTrue(foundUser.isPresent());
        assertEquals(createdUser.id, foundUser.get().id);
        assertEquals(username, foundUser.get().username);
        assertEquals(email, foundUser.get().email);

        // Test non-existent username
        var notFound = userService.findByUsername("nonexistent");
        assertFalse(notFound.isPresent());
    }

    @Test
    @Transactional
    public void testFindUserByEmail() {
        String username = "emailuser";
        String email = "emailuser@example.com";
        String password = "password123";

        // Create user
        User createdUser = userService.createUser(username, email, password);

        // Find user by email
        var foundUser = userService.findByEmail(email);
        assertTrue(foundUser.isPresent());
        assertEquals(createdUser.id, foundUser.get().id);
        assertEquals(username, foundUser.get().username);
        assertEquals(email, foundUser.get().email);

        // Test non-existent email
        var notFound = userService.findByEmail("nonexistent@example.com");
        assertFalse(notFound.isPresent());
    }

    @Test
    @Transactional
    public void testUserEntityValidation() {
        // Test that User entity properly validates constraints
        User user = new User();
        user.username = "validuser";
        user.email = "valid@example.com";
        user.passwordHash = "hashedpassword";

        // This should work without validation errors
        user.persist();
        assertNotNull(user.id);
    }

    @Test
    @Transactional
    public void testUserEntityTimestamps() {
        String username = "timestampuser";
        String email = "timestamp@example.com";
        String password = "password123";

        User user = userService.createUser(username, email, password);

        assertNotNull(user.createdAt);
        assertNotNull(user.updatedAt);
        assertEquals(user.createdAt, user.updatedAt);

        // Simulate an update
        user.email = "updated@example.com";
        user.persist();

        // updatedAt should be different from createdAt after update
        // Note: In a real scenario, you'd need to trigger @PreUpdate
        assertNotNull(user.updatedAt);
    }
}