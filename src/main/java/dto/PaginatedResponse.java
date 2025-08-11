package dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

/**
 * Paginated response DTO for list endpoints
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Paginated response wrapper")
public class PaginatedResponse<T> {

    @Schema(description = "List of items")
    private List<T> items;

    @Schema(description = "Pagination metadata")
    private PaginationMeta pagination;

    public PaginatedResponse() {
    }

    public PaginatedResponse(List<T> items, PaginationMeta pagination) {
        this.items = items;
        this.pagination = pagination;
    }

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public PaginationMeta getPagination() {
        return pagination;
    }

    public void setPagination(PaginationMeta pagination) {
        this.pagination = pagination;
    }

    /**
     * Pagination metadata
     */
    @Schema(description = "Pagination metadata")
    public static class PaginationMeta {

        @Schema(description = "Current page number", defaultValue = "1")
        private int page;

        @Schema(description = "Number of items per page", defaultValue = "10")
        private int size;

        @Schema(description = "Total number of items", defaultValue = "100")
        private long total;

        @Schema(description = "Total number of pages", defaultValue = "10")
        private int totalPages;

        @Schema(description = "Whether there is a next page", defaultValue = "true")
        private boolean hasNext;

        @Schema(description = "Whether there is a previous page", defaultValue = "false")
        private boolean hasPrevious;

        public PaginationMeta() {
        }

        public PaginationMeta(int page, int size, long total) {
            this.page = page;
            this.size = size;
            this.total = total;
            this.totalPages = (int) Math.ceil((double) total / size);
            this.hasNext = page < totalPages;
            this.hasPrevious = page > 1;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public boolean isHasNext() {
            return hasNext;
        }

        public void setHasNext(boolean hasNext) {
            this.hasNext = hasNext;
        }

        public boolean isHasPrevious() {
            return hasPrevious;
        }

        public void setHasPrevious(boolean hasPrevious) {
            this.hasPrevious = hasPrevious;
        }
    }
}