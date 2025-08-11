package rest;

import dto.ApiResponse;
import dto.blog.*;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.BlogPost;
import model.User;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import security.AuthenticationContext;
import service.BlogPostService;

import java.util.List;
import java.util.Optional;

@Path("/api/posts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Blog Posts", description = "Blog post management operations")
public class BlogResource {

    @Inject
    BlogPostService blogPostService;

    @Inject
    AuthenticationContext authContext;

    @GET
    @Operation(summary = "Get paginated list of blog posts", description = "Retrieve a paginated list of blog posts with optional search and filtering")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Blog posts retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = PaginatedBlogPostResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid pagination parameters", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response getPosts(
            @Parameter(description = "Page number (0-based)", example = "0") @QueryParam("page") @DefaultValue("0") @Min(0) int page,

            @Parameter(description = "Number of posts per page", example = "10") @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size,

            @Parameter(description = "Search term for title or content", example = "java") @QueryParam("search") String search,

            @Parameter(description = "Filter by tag", example = "technology") @QueryParam("tag") String tag) {

        try {
            List<BlogPost> posts;
            long totalCount;

            if (search != null && !search.trim().isEmpty()) {
                posts = blogPostService.searchPosts(search.trim());
                totalCount = posts.size();
                // Apply pagination manually for search results
                int startIndex = page * size;
                int endIndex = Math.min(startIndex + size, posts.size());
                posts = startIndex < posts.size() ? posts.subList(startIndex, endIndex) : List.of();
            } else if (tag != null && !tag.trim().isEmpty()) {
                posts = blogPostService.findByTag(tag.trim());
                totalCount = posts.size();
                // Apply pagination manually for tag filtering
                int startIndex = page * size;
                int endIndex = Math.min(startIndex + size, posts.size());
                posts = startIndex < posts.size() ? posts.subList(startIndex, endIndex) : List.of();
            } else {
                posts = blogPostService.findRecentPosts(page, size);
                totalCount = BlogPost.count();
            }

            User currentUser = authContext.getCurrentUser().orElse(null);
            List<BlogPostSummaryResponse> postResponses = posts.stream()
                    .map(post -> {
                        Boolean isLiked = currentUser != null ? post.isLikedByUser(currentUser) : null;
                        return BlogPostSummaryResponse.from(post, isLiked);
                    })
                    .toList();

            PaginatedBlogPostResponse.PaginationInfo pagination = PaginatedBlogPostResponse.PaginationInfo.of(page,
                    size, totalCount);

            PaginatedBlogPostResponse response = new PaginatedBlogPostResponse(postResponses, pagination);
            return Response.ok(ApiResponse.success(response)).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Failed to retrieve posts: " + e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get blog post by ID", description = "Retrieve a specific blog post by its ID")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Blog post retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = BlogPostResponse.class))),
            @APIResponse(responseCode = "404", description = "Blog post not found", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response getPost(
            @Parameter(description = "Blog post ID", example = "1", required = true) @PathParam("id") Long id) {

        Optional<BlogPost> postOpt = blogPostService.findById(id);
        if (postOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error("Blog post not found"))
                    .build();
        }

        BlogPost post = postOpt.get();
        User currentUser = authContext.getCurrentUser().orElse(null);
        Boolean isLiked = currentUser != null ? post.isLikedByUser(currentUser) : null;

        BlogPostResponse response = BlogPostResponse.from(post, isLiked);
        return Response.ok(ApiResponse.success(response)).build();
    }

    @POST
    @RolesAllowed("user")
    @Operation(summary = "Create a new blog post", description = "Create a new blog post (requires authentication)")
    @SecurityRequirement(name = "JWT")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Blog post created successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = BlogPostResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid request data", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response createPost(@Valid CreateBlogPostRequest request) {
        try {
            User currentUser = authContext.getCurrentUser()
                    .orElseThrow(() -> new SecurityException("Authentication required"));

            BlogPost post = blogPostService.createPost(
                    request.title(),
                    request.content(),
                    request.tags(),
                    currentUser);

            BlogPostResponse response = BlogPostResponse.from(post, false);
            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success(response, "Blog post created successfully"))
                    .build();

        } catch (SecurityException e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Failed to create post: " + e.getMessage()))
                    .build();
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("user")
    @Operation(summary = "Update a blog post", description = "Update an existing blog post (requires authentication and ownership)")
    @SecurityRequirement(name = "JWT")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Blog post updated successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = BlogPostResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid request data", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "401", description = "Authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "403", description = "Not authorized to update this post", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "404", description = "Blog post not found", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response updatePost(
            @Parameter(description = "Blog post ID", example = "1", required = true) @PathParam("id") Long id,
            @Valid UpdateBlogPostRequest request) {

        try {
            User currentUser = authContext.getCurrentUser()
                    .orElseThrow(() -> new SecurityException("Authentication required"));

            BlogPost updatedPost = blogPostService.updatePost(
                    id,
                    request.title(),
                    request.content(),
                    request.tags(),
                    currentUser);

            Boolean isLiked = updatedPost.isLikedByUser(currentUser);
            BlogPostResponse response = BlogPostResponse.from(updatedPost, isLiked);
            return Response.ok(ApiResponse.success(response, "Blog post updated successfully")).build();

        } catch (SecurityException e) {
            if (e.getMessage().contains("Authentication required")) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(ApiResponse.error(e.getMessage()))
                        .build();
            } else {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(ApiResponse.error(e.getMessage()))
                        .build();
            }
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Failed to update post: " + e.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("user")
    @Operation(summary = "Delete a blog post", description = "Delete an existing blog post (requires authentication and ownership)")
    @SecurityRequirement(name = "JWT")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Blog post deleted successfully"),
            @APIResponse(responseCode = "401", description = "Authentication required", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "403", description = "Not authorized to delete this post", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class))),
            @APIResponse(responseCode = "404", description = "Blog post not found", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = ApiResponse.class)))
    })
    public Response deletePost(
            @Parameter(description = "Blog post ID", example = "1", required = true) @PathParam("id") Long id) {

        try {
            User currentUser = authContext.getCurrentUser()
                    .orElseThrow(() -> new SecurityException("Authentication required"));

            blogPostService.deletePost(id, currentUser);
            return Response.noContent().build();

        } catch (SecurityException e) {
            if (e.getMessage().contains("Authentication required")) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(ApiResponse.error(e.getMessage()))
                        .build();
            } else {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(ApiResponse.error(e.getMessage()))
                        .build();
            }
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Failed to delete post: " + e.getMessage()))
                    .build();
        }
    }
}