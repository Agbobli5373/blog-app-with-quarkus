package dto.blog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to update an existing blog post")
public record UpdateBlogPostRequest(
        @NotBlank(message = "Title is required") 
        @Size(max = 200, message = "Title must not exceed 200 characters") 
        @Schema(description = "Blog post title", defaultValue = "My Updated Blog Post", required = true) String title,

        @NotBlank(message = "Content is required") 
        @Schema(description = "Blog post content", defaultValue = "This is the updated content...", required = true) 
        String content,

        @Size(max = 500, message = "Tags must not exceed 500 characters") 
        @Schema(description = "Comma-separated tags", defaultValue = "technology,programming,java,updated", required = false) 
        String tags) {}