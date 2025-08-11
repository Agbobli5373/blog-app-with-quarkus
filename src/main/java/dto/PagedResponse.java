package dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

/**
 * Paginated response wrapper for list endpoints
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Paginated response wrapper")
public class PagedResponse<T> {

    @Schema(description = "List of items for current page")
    private List<T> content;

    @Schema(description = "Pagination metadata")
    private PageMetadata page;

    public PagedResponse() {
    }

    public PagedResponse(List<T> content, PageMetadata page) {
        this.content = content;
        this.page = page;
    }

    public static <T> PagedResponse<T> of(List<T> content, int pageNumber, int pageSize, long totalElements) {
        PageMetadata metadata = new PageMetadata(pageNumber, pageSize, totalElements);
        return new PagedResponse<>(content, metadata);
    }

    // Getters and setters
    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public PageMetadata getPage() {
        return page;
    }

    public void setPage(PageMetadata page) {
        this.page = page;
    }

    /**
     * Pagination metadata
     */
    @Schema(description = "Pagination metadata")
    public static class PageMetadata {

        @Schema(description = "Current page number (0-based)", example = "0")
        private int number;

        @Schema(description = "Number of items per page", example = "20")
        private int size;

        @Schema(description = "Total number of elements", example = "150")
        private long totalElements;

        @Schema(description = "Total number of pages", example = "8")
        private int totalPages;

        @Schema(description = "Whether this is the first page", example = "true")
        private boolean first;

        @Schema(description = "Whether this is the last page", example = "false")
        private boolean last;

        @Schema(description = "Number of elements in current page", example = "20")
        private int numberOfElements;

        public PageMetadata() {
        }

        public PageMetadata(int number, int size, long totalElements) {
            this.number = number;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = (int) Math.ceil((double) totalElements / size);
            this.first = number == 0;
            this.last = number >= totalPages - 1;
            this.numberOfElements = calculateNumberOfElements(number, size, totalElements);
        }

        private int calculateNumberOfElements(int pageNumber, int pageSize, long totalElements) {
            if (totalElements == 0)
                return 0;

            long startElement = (long) pageNumber * pageSize;
            if (startElement >= totalElements)
                return 0;

            long endElement = Math.min(startElement + pageSize, totalElements);
            return (int) (endElement - startElement);
        }

        // Getters and setters
        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public boolean isFirst() {
            return first;
        }

        public void setFirst(boolean first) {
            this.first = first;
        }

        public boolean isLast() {
            return last;
        }

        public void setLast(boolean last) {
            this.last = last;
        }

        public int getNumberOfElements() {
            return numberOfElements;
        }

        public void setNumberOfElements(int numberOfElements) {
            this.numberOfElements = numberOfElements;
        }
    }
}