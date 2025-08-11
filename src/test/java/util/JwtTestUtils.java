package util;

import io.smallrye.jwt.build.Jwt;
import model.User;

import java.time.Duration;
import java.util.Set;

public class JwtTestUtils {

    public static String generateTestToken(User user) {
        return generateTestToken(user.id, user.username);
    }

    public static String generateTestToken(Long userId, String username) {
        return Jwt.issuer("https://blog-app.com")
                .audience("blog-users")
                .subject(username)
                .groups(Set.of("user"))
                .claim("userId", userId)
                .expiresIn(Duration.ofHours(1))
                .sign();
    }

    public static String generateTestTokenForDifferentUser(Long userId, String username) {
        return generateTestToken(userId, username);
    }
}