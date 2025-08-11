package dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized error response for API endpoints
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response format")
public class ErrorResponse {

    @Schema(description = "Error code", example = "VALIDATION_ERROR")
    private String code;

    @Schema(description = "Error message", example = "Invalid input data")
    private String message;

    @Schema(description = "Detailed error information")
    private List<ErrorDetail> details;

    @Schema(description = "Error timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Request path where error occurred", example = "/api/auth/register")
    private String path;

    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(String code, String message) {
        this();
        this.code = code;
        this.message = message;
    }

    public ErrorResponse(String code, String message, String path) {
        this();
        this.code = code;
        this.message = message;
        this.path = path;
    }

    public ErrorResponse(String code, String message, List<ErrorDetail> details, String path) {
        this();
        this.code = code;
        this.message = message;
        this.details = details;
        this.path = path;
    }

    // Static factory methods
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message);
    }

    public static ErrorResponse of(String code, String message, String path) {
        return new ErrorResponse(code, message, path);
    }

    public static ErrorResponse validation(String message, List<ErrorDetail> details, String path) {
        return new ErrorResponse("VALIDATION_ERROR", message, details, path);
    }

    public static ErrorResponse notFound(String message, String path) {
        return new ErrorResponse("NOT_FOUND", message, path);
    }

    public static ErrorResponse unauthorized(String message, String path) {
        return new ErrorResponse("UNAUTHORIZED", message, path);
    }

    public static ErrorResponse forbidden(String message, String path) {
        return new ErrorResponse("FORBIDDEN", message, path);
    }

    public static ErrorResponse conflict(String message, String path) {
        return new ErrorResponse("CONFLICT", message, path);
    }

    public static ErrorResponse internal(String message, String path) {
        return new ErrorResponse("INTERNAL_ERROR", message, path);
    }

    // Getters and setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<ErrorDetail> getDetails() {
        return details;
    }

    public void setDetails(List<ErrorDetail> details) {
        this.details = details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
}

/**
     * Detailed error information for validation errors
     */
    @Schema(description = "Detailed error information")
    public static class ErrorDetail {

        @Schema(description = "Field name that caused the error", example = "email")
        private String field;

        @Schema(description = "Error message for the field", example = "Email format is invalid")
        private String message;

        @Schema(description = "Rejected value", example = "invalid-email")
        private Object rejectedValue;

        public ErrorDetail() {}

        public ErrorDetail(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public ErrorDetail(String field, String message, Object rejectedValue) {
            this.field = field;
            this.message = message;
            this.rejectedValue = rejectedValue;
        }

        // Getters and setters
        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Object getRejectedValue() {
            return rejectedValue;
        }

        public void setRejectedValue(Object rejectedValue) {
            this.rejectedValue = rejectedValue;
        }
    }
}