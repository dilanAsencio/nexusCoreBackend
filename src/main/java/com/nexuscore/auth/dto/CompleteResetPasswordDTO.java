package com.nexuscore.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Complete password reset request DTO
 * 
 * Used to complete the password reset process with a valid reset token.
 * Contains the new password and reset token from email.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteResetPasswordDTO {

    /**
     * Password reset token from email
     * 
     * Secure token sent via email that authorizes password reset.
     * Must be valid and not expired.
     */
    @NotBlank(message = "Reset token is required")
    private String resetToken;

    /**
     * New password
     * 
     * Must meet the same security requirements as password change.
     */
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character (@$!%*?&)"
    )
    private String newPassword;

    /**
     * Confirmation of new password
     * 
     * Must match the new password exactly.
     */
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
}