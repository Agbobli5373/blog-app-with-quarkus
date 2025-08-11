package dto.blog;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Paginated blog post response")
public record PaginatedBlogPostResponse(
        @Schema(description = "List of blog posts")
        List<BlogPostSummaryResponse> posts,

        @Schema(description = "Pagination metadata")
        PaginationInfo pagination
) {
    @Schema(description = "Pagination information")
    public record PaginationInfo(
            @Schema(description = "Current page number (0-based)", example = "0")
            int page,

            @Schema(description = "Number of items per page", example = "10")
            int size,

            @Schema(description = "Total number of items", example = "50")
            long total,

            @Schema(description = "Total number of pages", example = "5")
            int totalPages,

            @Schema(description = "Whether there is a next page", example = "true")
            boolean hasNext,

            @Schema(description = "Whether there is a previous page", example = "false")
            boolean hasPrevious
    ) {
        public static PaginationInfo of(int page, int size, long total) {
            int totalPages = (int) Math.ceil((double) total / size);
            return new PaginationInfo(
                page,
                size,
                total,
                totalPages,
                page < totalPages - 1,
                page > 0
            );
        }
    }
}