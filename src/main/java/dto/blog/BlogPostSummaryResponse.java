package dto.blog;

import com.fasterxml.jackson.annotation.JsonProperty;
import model.BlogPost;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Schema(description = "Blog post summary response for listings")
public record BlogPostSummaryResponse(
        @Schema(description = "Blog post ID", example = "1") Long id,

        @Schema(description = "Blog post title", example = "My First Blog Post") String title,

        @Schema(description = "Blog post content preview (first 200 characters)", example = "This is the content of my first blog post...") String preview,

        @Schema(description = "List of tags", example = "[\"technology\", \"programming\", \"java\"]") List<String> tags,

        @JsonProperty("created_at") @Schema(description = "Creation timestamp", example = "2024-01-15T10:30:00") LocalDateTime createdAt,

        @JsonProperty("updated_at") @Schema(description = "Last update timestamp", example = "2024-01-15T10:30:00") LocalDateTime updatedAt,

        @Schema(description = "Author information") AuthorInfo author,

        @JsonProperty("like_count") @Schema(description = "Number of likes", example = "5") long likeCount,

        @JsonProperty("comment_count") @Schema(description = "Number of comments", example = "3") long commentCount,

        @JsonProperty("is_liked") @Schema(description = "Whether current user has liked this post", example = "false") Boolean isLiked) {
    public static BlogPostSummaryResponse from(BlogPost post) {
        return from(post, null);
    }

    public static BlogPostSummaryResponse from(BlogPost post, Boolean isLiked) {
        List<String> tagList = post.tags != null && !post.tags.trim().isEmpty()
                ? Arrays.stream(post.tags.split(","))
                        .map(String::trim)
                        .filter(tag -> !tag.isEmpty())
                        .toList()
                : List.of();

        String preview = post.content.length() > 200
                ? post.content.substring(0, 200) + "..."
                : post.content;

        return new BlogPostSummaryResponse(
                post.id,
                post.title,
                preview,
                tagList,
                post.createdAt,
                post.updatedAt,
                new AuthorInfo(post.author.id, post.author.username, post.author.email),
                post.getLikeCount(),
                post.getCommentCount(),
                isLiked);
    }

    @Schema(description = "Author information")
    public record AuthorInfo(
            @Schema(description = "Author ID", example = "1") Long id,

            @Schema(description = "Author username", example = "johndoe") String username,

            @Schema(description = "Author email", example = "john@example.com") String email) {
    }
}