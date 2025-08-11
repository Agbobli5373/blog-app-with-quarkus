package dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to change user password")
public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required") @Schema(description = "Current password for verification", example = "currentPassword123") String currentPassword,

        @NotBlank(message = "New password is required") @Size(min = 6, max = 100, message = "New password must be between 6 and 100 characters") @Schema(description = "New password", example = "newPassword123") String newPassword) {
}