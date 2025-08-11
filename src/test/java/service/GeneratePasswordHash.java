package service;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

class GeneratePasswordHash {

    @Test
    void generatePasswordHash() {
        String password = "password";
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);

        // Verify it works
        System.out.println("Verification: " + BCrypt.checkpw(password, hash));
    }
}