package com.nexuscore.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token refresh request DTO
 * 
 * Used to refresh an access token using a valid refresh token.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequestDTO {

    /**
     * Refresh token for obtaining new access token
     * 
     * Valid refresh token that was issued during login.
     * Must not be expired or revoked.
     */
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}