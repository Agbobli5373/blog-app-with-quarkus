package security;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import model.User;
import org.eclipse.microprofile.jwt.JsonWebToken;
import service.UserService;

import java.util.Optional;

@RequestScoped
public class AuthenticationContext {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    JsonWebToken jwt;

    @Inject
    UserService userService;

    private User currentUser;

    public boolean isAuthenticated() {
        return securityIdentity != null && !securityIdentity.isAnonymous();
    }

    public Optional<User> getCurrentUser() {
        if (currentUser != null) {
            return Optional.of(currentUser);
        }

        if (!isAuthenticated()) {
            return Optional.empty();
        }

        try {
            // Try to get userId from JWT token first
            if (jwt != null) {
                Long userId = jwt.getClaim("userId");
                if (userId != null) {
                    currentUser = userService.findById(userId).orElse(null);
                    return Optional.ofNullable(currentUser);
                }
            }
        } catch (Exception e) {
            // JWT might not be available or invalid, try fallback for test scenarios
        }

        // Fallback for test scenarios - try to find user by username from security
        // identity
        try {
            String username = securityIdentity.getPrincipal().getName();
            if (username != null) {
                currentUser = userService.findByUsername(username).orElse(null);
                return Optional.ofNullable(currentUser);
            }
        } catch (Exception e) {
            // Ignore and return empty
        }

        return Optional.empty();
    }

    public String getCurrentUsername() {
        Optional<User> user = getCurrentUser();
        return user.map(u -> u.username).orElse(null);
    }
}