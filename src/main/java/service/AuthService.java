package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import model.User;

@ApplicationScoped
public class AuthService {

    @Inject
    UserService userService;

    @Inject
    JwtService jwtService;

    public static class LoginResult {
        public final boolean success;
        public final String token;
        public final String refreshToken;
        public final User user;
        public final String errorMessage;

        private LoginResult(boolean success, String token, String refreshToken, User user, String errorMessage) {
            this.success = success;
            this.token = token;
            this.refreshToken = refreshToken;
            this.user = user;
            this.errorMessage = errorMessage;
        }

        public static LoginResult success(String token, String refreshToken, User user) {
            return new LoginResult(true, token, refreshToken, user, null);
        }

        public static LoginResult failure(String errorMessage) {
            return new LoginResult(false, null, null, null, errorMessage);
        }
    }

    public LoginResult authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return LoginResult.failure("Username is required");
        }

        if (password == null || password.trim().isEmpty()) {
            return LoginResult.failure("Password is required");
        }

        if (!userService.validateCredentials(username, password)) {
            return LoginResult.failure("Invalid username or password");
        }

        User user = userService.findByUsername(username).orElse(null);
        if (user == null) {
            return LoginResult.failure("User not found");
        }

        String token = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return LoginResult.success(token, refreshToken, user);
    }
}