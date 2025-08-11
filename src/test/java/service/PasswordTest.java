package service;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

class PasswordTest {

    @Test
    void testPasswordHash() {
        String hash = "$2a$10$N9qo8uLOickgx2ZMRZoMye.Uo0fy2gPh6cpAGRfbbAhU1VS6wrm.O";

        // Test common passwords
        String[] commonPasswords = { "password", "123456", "admin", "test", "secret", "password123" };

        for (String password : commonPasswords) {
            if (BCrypt.checkpw(password, hash)) {
                System.out.println("Password found: " + password);
                assertTrue(true);
                return;
            }
        }

        fail("Could not determine the password for the hash");
    }
}