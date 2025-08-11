package rest;

import dto.ApiResponse;
import dto.user.ChangePasswordRequest;
import dto.user.PublicUserProfileResponse;
import dto.user.UpdateProfileRequest;
import dto.user.UserProfileResponse;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import model.User;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import security.AuthenticationContext;
import service.UserService;

import java.util.Optional;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "User Profile", description = "User profile management operations")
public class UserResource {

    @Inject
    UserService userService;

    @Inject
    AuthenticationContext authContext;

    @GET
    @Path("/me")
    @RolesAllowed("user")
    @Operation(summary = "Get current user profile", description = "Retrieve the authenticated user's profile information")
    @SecurityRequirement(name = "bearerAuth")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "User profile retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = UserProfileResponse.class))),
            @APIResponse(responseCode = "401", description = "Unauthorized - authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response getCurrentUserProfile() {
        Optional<User> currentUser = authContext.getCurrentUser();

        if (currentUser.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error("Authentication required"))
                    .build();
        }

        User user = currentUser.get();
        UserProfileResponse response = new UserProfileResponse(
                user.id,
                user.username,
                user.email,
                user.createdAt,
                user.updatedAt);

        return Response.ok(ApiResponse.success(response)).build();
    }

    @PUT
    @Path("/me")
    @RolesAllowed("user")
    @Operation(summary = "Update current user profile", description = "Update the authenticated user's profile information")
    @SecurityRequirement(name = "bearerAuth")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Profile updated successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = UserProfileResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid input data or validation errors", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Unauthorized - authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "409", description = "Email already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response updateCurrentUserProfile(@Valid UpdateProfileRequest request) {
        Optional<User> currentUser = authContext.getCurrentUser();

        if (currentUser.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error("Authentication required"))
                    .build();
        }

        try {
            User user = currentUser.get();
            User updatedUser = userService.updateProfile(user.id, request.email());

            UserProfileResponse response = new UserProfileResponse(
                    updatedUser.id,
                    updatedUser.username,
                    updatedUser.email,
                    updatedUser.createdAt,
                    updatedUser.updatedAt);

            return Response.ok(ApiResponse.success(response, "Profile updated successfully")).build();

        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Email already exists")) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(ApiResponse.error(e.getMessage()))
                        .build();
            }
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Profile update failed: " + e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get public user profile", description = "Retrieve public profile information for any user")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Public user profile retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = PublicUserProfileResponse.class))),
            @APIResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response getPublicUserProfile(@PathParam("id") Long userId) {
        Optional<User> user = userService.findById(userId);

        if (user.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error("User not found"))
                    .build();
        }

        User foundUser = user.get();
        PublicUserProfileResponse response = new PublicUserProfileResponse(
                foundUser.id,
                foundUser.username,
                foundUser.createdAt);

        return Response.ok(ApiResponse.success(response)).build();
    }

    @GET
    @Path("/{id}/posts")
    @Operation(summary = "Get user's posts", description = "Retrieve all posts published by a specific user with pagination support")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "User posts retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = dto.PaginatedResponse.class))),
            @APIResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response getUserPosts(
            @PathParam("id") Long userId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        Optional<User> user = userService.findById(userId);
        if (user.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error("User not found"))
                    .build();
        }

        // Get user's posts with pagination
        List<model.BlogPost> posts = model.BlogPost.findByAuthorId(userId);

        // Apply pagination manually since we're using a simple list
        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, posts.size());

        List<model.BlogPost> paginatedPosts = posts.subList(
                Math.min(startIndex, posts.size()),
                Math.min(endIndex, posts.size()));

        // Convert to DTOs
        List<dto.blog.BlogPostResponse> postResponses = paginatedPosts.stream()
                .map(post -> new dto.blog.BlogPostResponse(
                        post.id,
                        post.title,
                        post.content,
                        post.tags,
                        post.createdAt,
                        post.updatedAt,
                        new dto.blog.BlogPostResponse.AuthorInfo(
                                post.author.id,
                                post.author.username),
                        post.getLikeCount(),
                        post.getCommentCount(),
                        false // User like status not relevant for this endpoint
                ))
                .toList();

        dto.PaginatedResponse<dto.blog.BlogPostResponse> response = new dto.PaginatedResponse<>(
                postResponses,
                page,
                size,
                posts.size());

        return Response.ok(ApiResponse.success(response)).build();
    }

    @PUT
    @Path("/me/password")
    @RolesAllowed("user")
    @Operation(summary = "Change user password", description = "Change the authenticated user's password with current password verification")
    @SecurityRequirement(name = "bearerAuth")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Password changed successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid input data or current password incorrect", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Unauthorized - authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response changePassword(@Valid ChangePasswordRequest request) {
        Optional<User> currentUser = authContext.getCurrentUser();

        if (currentUser.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error("Authentication required"))
                    .build();
        }

        try {
            User user = currentUser.get();
            userService.changePassword(user.id, request.currentPassword(), request.newPassword());

            return Response.ok(ApiResponse.successWithMessage("Password changed successfully")).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Password change failed: " + e.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/me")
    @RolesAllowed("user")
    @Operation(summary = "Deactivate user account", description = "Deactivate the authenticated user's account")
    @SecurityRequirement(name = "bearerAuth")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Account deactivated successfully"),
            @APIResponse(responseCode = "401", description = "Unauthorized - authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response deactivateAccount() {
        Optional<User> currentUser = authContext.getCurrentUser();

        if (currentUser.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error("Authentication required"))
                    .build();
        }

        try {
            User user = currentUser.get();
            userService.deleteUser(user.id);

            return Response.noContent().build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Account deactivation failed: " + e.getMessage()))
                    .build();
        }
    }
}