package dto.blog;

import com.fasterxml.jackson.annotation.JsonProperty;
import model.BlogPost;import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Schema(description = "Blog post response with full details")
public record BlogPostResponse(
        @Schema(description = "Blog post ID", defaultValue = "1")
        Long id,

        @Schema(description = "Blog post title", defaultValue = "My First Blog Post")
        String title,

        @Schema(description = "Blog post content", defaultValue = "This is the content of my first blog post...")
        String content,

        @Schema(description = "List of tags", defaultValue = "[\"technology\", \"programming\", \"java\"]")
        List<String> tags,

        @JsonProperty("created_at")
        @Schema(description = "Creation timestamp", defaultValue = "2024-01-15T10:30:00")
        LocalDateTime createdAt,

        @JsonProperty("updated_at")
        @Schema(description = "Last update timestamp", defaultValue = "2024-01-15T10:30:00")
        LocalDateTime updatedAt,

        @Schema(description = "Author information")
        AuthorInfo author,

        @JsonProperty("like_count")
        @Schema(description = "Number of likes", example = "5")
        long likeCount,

        @JsonProperty("comment_count")
        @Schema(description = "Number of comments", example = "3")
        long commentCount,

        @JsonProperty("is_liked")
        @Schema(description = "Whether current user has liked this post", example = "false")
        Boolean isLiked
) {
    public static BlogPostResponse from(BlogPost post) {
        return from(post, null);
    }

    public static BlogPostResponse from(BlogPost post, Boolean isLiked) {
        List<String> tagList = post.tags != null && !post.tags.trim().isEmpty() 
            ? Arrays.stream(post.tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList()
            : List.of();

        return new BlogPostResponse(
            post.id,
            post.title,
            post.content,
            tagList,
            post.createdAt,
            post.updatedAt,
            new AuthorInfo(post.author.id, post.author.username, post.author.email),
            post.getLikeCount(),
            post.getCommentCount(),
            isLiked
        );
    }

    @Schema(description = "Author information")
    public record AuthorInfo(
            @Schema(description = "Author ID", example = "1")
            Long id,

            @Schema(description = "Author username", example = "johndoe")
            String username,

            @Schema(description = "Author email", example = "john@example.com")
            String email
    ) {}
}