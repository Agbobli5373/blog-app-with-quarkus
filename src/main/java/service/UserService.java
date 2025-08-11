package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import model.User;
import java.util.List;
import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;

@ApplicationScoped
public class UserService {

    @Transactional
    public User createUser(String username, String email, String password) {
        // Check if user already exists
        if (User.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (User.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.username = username;
        user.email = email;
        user.passwordHash = hashPassword(password);
        user.persist();
        return user;
    }

    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(User.findByUsername(username));
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(User.findByEmail(email));
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(User.findById(id));
    }

    public List<User> findAll() {
        return User.listAll();
    }

    @Transactional
    public User updateUser(Long id, String email) {
        User user = User.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Check if email is already taken by another user
        User existingUser = User.findByEmail(email);
        if (existingUser != null && !existingUser.id.equals(id)) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.email = email;
        return user;
    }

    @Transactional
    public User updateProfile(Long userId, String email) {
        User user = User.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Check if email is already taken by another user
        User existingUser = User.findByEmail(email);
        if (existingUser != null && !existingUser.id.equals(userId)) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.email = email;
        return user;
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = User.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Verify current password
        if (!BCrypt.checkpw(currentPassword, user.passwordHash)) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Update to new password
        user.passwordHash = hashPassword(newPassword);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = User.findById(id);
        if (user != null) {
            user.delete();
        }
    }

    public boolean validateCredentials(String username, String password) {
        User user = User.findByUsername(username);
        if (user == null) {
            return false;
        }
        return BCrypt.checkpw(password, user.passwordHash);
    }
}