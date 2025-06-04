package com.nexuscore.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Password reset request DTO
 * 
 * Used to initiate the password reset process.
 * Accepts either username or email address.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequestDTO {

    /**
     * Username or email address for password reset
     * 
     * Can be either the username or email address.
     * The system will search for both to find the user.
     */
    @NotBlank(message = "Username or email is required")
    @Size(min = 3, max = 100, message = "Username or email must be between 3 and 100 characters")
    private String usernameOrEmail;

    /**
     * Optional captcha token for bot prevention
     * 
     * Can be used to prevent automated password reset attacks.
     * Implementation depends on captcha service used.
     */
    private String captchaToken;
}