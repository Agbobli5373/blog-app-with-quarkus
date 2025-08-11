package rest;

import dto.auth.*;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.User;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import service.AuthService;
import service.JwtService;
import service.UserService;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Authentication", description = "User authentication and authorization operations")
public class AuthResource {

    @Inject
    UserService userService;

    @Inject
    AuthService authService;

    @Inject
    JwtService jwtService;

    @POST
    @Path("/register")
    @PermitAll
    @Operation(summary = "Register a new user", description = "Create a new user account with username, email, and password")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "User registered successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = AuthResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid input data or validation errors", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class))),
            @APIResponse(responseCode = "409", description = "Username or email already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class)))
    })
    public Response register(@Valid RegisterRequest request) {
        try {
            // Check if username already exists
            if (User.existsByUsername(request.username())) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(dto.ApiResponse.error("Username already exists"))
                        .build();
            }

            // Check if email already exists
            if (User.existsByEmail(request.email())) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(dto.ApiResponse.error("Email already exists"))
                        .build();
            }

            // Create user
            User user = userService.createUser(request.username(), request.email(), request.password());

            // Generate tokens
            String accessToken = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);
            Long expiresIn = jwtService.getTokenExpirationTime();

            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                    user.id, user.username, user.email);

            AuthResponse response = new AuthResponse(accessToken, refreshToken, expiresIn, userInfo);

            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(dto.ApiResponse.error("Registration failed: " + e.getMessage()))
                    .build();
        }
    }

    @POST
    @Path("/login")
    @PermitAll
    @Operation(summary = "Authenticate user", description = "Login with username and password to receive JWT tokens")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Login successful", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = AuthResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid input data", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Invalid credentials", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class)))
    })
    public Response login(@Valid LoginRequest request) {
        AuthService.LoginResult result = authService.authenticate(request.username(), request.password());

        if (!result.success) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(dto.ApiResponse.error(result.errorMessage))
                    .build();
        }

        Long expiresIn = jwtService.getTokenExpirationTime();
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                result.user.id, result.user.username, result.user.email);

        AuthResponse response = new AuthResponse(result.token, result.refreshToken, expiresIn, userInfo);

        return Response.ok(response).build();
    }

    @POST
    @Path("/refresh")
    @PermitAll
    @Operation(summary = "Refresh access token", description = "Get a new access token using a valid refresh token")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Token refreshed successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = TokenResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid input data", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Invalid or expired refresh token", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class)))
    })
    public Response refresh(@Valid TokenRefreshRequest request) {
        try {
            if (!jwtService.validateRefreshToken(request.refreshToken())) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(dto.ApiResponse.error("Invalid or expired refresh token"))
                        .build();
            }

            String username = jwtService.extractUsernameFromRefreshToken(request.refreshToken());
            User user = User.findByUsername(username);

            if (user == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(dto.ApiResponse.error("User not found"))
                        .build();
            }

            String newAccessToken = jwtService.generateToken(user);
            Long expiresIn = jwtService.getTokenExpirationTime();

            TokenResponse response = new TokenResponse(newAccessToken, expiresIn);

            return Response.ok(response).build();

        } catch (Exception e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(dto.ApiResponse.error("Token refresh failed: " + e.getMessage()))
                    .build();
        }
    }

    @POST
    @Path("/logout")
    @Operation(summary = "Logout user", description = "Invalidate user tokens and logout")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Logout successful", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Unauthorized - invalid or missing token", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.ApiResponse.class)))
    })
    public Response logout(@HeaderParam("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(dto.ApiResponse.error("Authorization header required"))
                        .build();
            }

            String token = authHeader.substring(7); // Remove "Bearer " prefix

            // Validate the token first
            if (!jwtService.validateToken(token)) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(dto.ApiResponse.error("Invalid or expired token"))
                        .build();
            }

            // Invalidate the access token
            jwtService.invalidateToken(token);

            return Response.ok(dto.ApiResponse.success("Logout successful")).build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(dto.ApiResponse.error("Logout failed: " + e.getMessage()))
                    .build();
        }
    }
}