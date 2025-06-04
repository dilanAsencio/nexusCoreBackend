package com.nexuscore.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login request DTO for user authentication
 * 
 * Contains credentials required for user authentication.
 * Validates input format and ensures required fields are present.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    /**
     * Username for authentication
     * 
     * Can be either the actual username or email address.
     * Must not be blank and should be between 3-50 characters.
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /**
     * Password for authentication
     * 
     * User's password for login. Must not be blank.
     * Frontend should ensure this is sent securely over HTTPS.
     */
    @NotBlank(message = "Password is required")
    private String password;

    /**
     * Optional remember me flag
     * 
     * When true, extends the session duration.
     * Defaults to false for security.
     */
    @Builder.Default
    private Boolean rememberMe = false;
}