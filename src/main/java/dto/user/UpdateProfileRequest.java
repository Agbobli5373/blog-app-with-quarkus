package dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to update user profile information")
public record UpdateProfileRequest(
        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") @Schema(description = "New email address", example = "newemail@example.com") String email) {
}