package service;

import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import model.User;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class JwtService {

    @ConfigProperty(name = "smallrye.jwt.new-token.issuer")
    String issuer;

    @ConfigProperty(name = "smallrye.jwt.new-token.audience")
    String audience;

    @Inject
    JWTParser jwtParser;

    // Simple in-memory token blacklist (in production, use Redis or database)
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    private static final Duration ACCESS_TOKEN_DURATION = Duration.ofHours(24);
    private static final Duration REFRESH_TOKEN_DURATION = Duration.ofDays(7);

    public String generateToken(User user) {
        return Jwt.issuer(issuer)
                .audience(audience)
                .subject(user.username)
                .claim("userId", user.id)
                .claim("email", user.email)
                .claim("type", "access")
                .groups(Set.of("user"))
                .expiresIn(ACCESS_TOKEN_DURATION)
                .sign();
    }

    public String generateRefreshToken(User user) {
        return Jwt.issuer(issuer)
                .audience(audience)
                .subject(user.username)
                .claim("userId", user.id)
                .claim("type", "refresh")
                .groups(Set.of("user"))
                .expiresIn(REFRESH_TOKEN_DURATION)
                .sign();
    }

    public Long getTokenExpirationTime() {
        return ACCESS_TOKEN_DURATION.toSeconds();
    }

    public Long getRefreshTokenExpirationTime() {
        return REFRESH_TOKEN_DURATION.toSeconds();
    }

    public boolean validateToken(String token) {
        if (isTokenBlacklisted(token)) {
            return false;
        }

        try {
            JsonWebToken jwt = jwtParser.parse(token);
            return jwt.getExpirationTime() > System.currentTimeMillis() / 1000;
        } catch (ParseException e) {
            return false;
        }
    }

    public boolean validateRefreshToken(String refreshToken) {
        if (isTokenBlacklisted(refreshToken)) {
            return false;
        }

        try {
            JsonWebToken jwt = jwtParser.parse(refreshToken);
            String tokenType = jwt.getClaim("type");
            return "refresh".equals(tokenType) && jwt.getExpirationTime() > System.currentTimeMillis() / 1000;
        } catch (ParseException e) {
            return false;
        }
    }

    public String extractUsernameFromToken(String token) {
        try {
            JsonWebToken jwt = jwtParser.parse(token);
            return jwt.getSubject();
        } catch (ParseException e) {
            throw new RuntimeException("Invalid token", e);
        }
    }

    public String extractUsernameFromRefreshToken(String refreshToken) {
        try {
            JsonWebToken jwt = jwtParser.parse(refreshToken);
            return jwt.getSubject();
        } catch (ParseException e) {
            throw new RuntimeException("Invalid refresh token", e);
        }
    }

    public Long extractUserIdFromToken(String token) {
        try {
            JsonWebToken jwt = jwtParser.parse(token);
            Object userIdClaim = jwt.getClaim("userId");
            if (userIdClaim instanceof Number) {
                return ((Number) userIdClaim).longValue();
            }
            return Long.valueOf(userIdClaim.toString());
        } catch (ParseException e) {
            throw new RuntimeException("Invalid token", e);
        }
    }

    public void invalidateToken(String token) {
        if (token != null && !token.trim().isEmpty()) {
            blacklistedTokens.add(token);
        }
    }

    public void invalidateRefreshToken(String refreshToken) {
        if (refreshToken != null && !refreshToken.trim().isEmpty()) {
            blacklistedTokens.add(refreshToken);
        }
    }

    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }

    public void invalidateAllUserTokens(String username) {
        // In a production system, you would query all tokens for this user
        // and add them to the blacklist. For now, this is a placeholder.
        // This would typically involve storing token metadata in a database.
    }

    public String getTokenType(String token) {
        try {
            JsonWebToken jwt = jwtParser.parse(token);
            return jwt.getClaim("type");
        } catch (ParseException e) {
            return null;
        }
    }

    public Instant getTokenExpiration(String token) {
        try {
            JsonWebToken jwt = jwtParser.parse(token);
            return Instant.ofEpochSecond(jwt.getExpirationTime());
        } catch (ParseException e) {
            return null;
        }
    }
}