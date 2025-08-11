package dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "User profile information response")
public record UserProfileResponse(
        @Schema(description = "User ID", example = "1") Long id,

        @Schema(description = "Username", example = "johndoe") String username,

        @Schema(description = "Email address", example = "john@example.com") String email,

        @Schema(description = "Account creation timestamp", example = "2024-01-15T10:30:00") @JsonProperty("created_at") LocalDateTime createdAt,

        @Schema(description = "Last profile update timestamp", example = "2024-01-15T10:30:00") @JsonProperty("updated_at") LocalDateTime updatedAt) {
}