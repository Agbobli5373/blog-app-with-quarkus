package dto.blog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to create a new blog post")
public record CreateBlogPostRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        @Schema(description = "Blog post title", defaultValue = "My First Blog Post", required = true)
        String title,

        @NotBlank(message = "Content is required")
        @Schema(description = "Blog post content", defaultValue = "This is the content of my first blog post...", required = true)
        String content,

        @Size(max = 500, message = "Tags must not exceed 500 characters")
        @Schema(description = "Comma-separated tags", defaultValue = "technology,programming,java", required = false)
        String tags
) {}