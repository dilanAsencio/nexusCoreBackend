package com.nexuscore.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Password change request DTO
 * 
 * Used when an authenticated user wants to change their password.
 * Requires current password for security verification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequestDTO {

    /**
     * Current password for verification
     * 
     * User must provide their current password to change it.
     * This prevents unauthorized password changes.
     */
    @NotBlank(message = "Current password is required")
    private String currentPassword;

    /**
     * New password
     * 
     * Must meet security requirements:
     * - At least 8 characters long
     * - Contains uppercase and lowercase letters
     * - Contains at least one digit
     * - Contains at least one special character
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
     * Validated at the service layer to ensure passwords match.
     */
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
}