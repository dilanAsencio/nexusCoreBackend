package com.nexuscore.auth.controller;

import com.nexuscore.auth.dto.AuthResponseDTOs;
import com.nexuscore.auth.dto.LoginRequestDTO;
import com.nexuscore.auth.dto.ChangePasswordRequestDTO;
import com.nexuscore.auth.dto.ResetPasswordRequestDTO;
import com.nexuscore.auth.exception.TemporaryPasswordSentException;
import com.nexuscore.auth.dto.CompleteResetPasswordDTO;
import com.nexuscore.auth.dto.RefreshTokenRequestDTO;
import com.nexuscore.auth.service.AuthService;
import com.nexuscore.auth.service.EmailService;
import com.nexuscore.common.exception.ApiResponse;
import com.nexuscore.common.util.TenantContext;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
@CrossOrigin(origins = { "http://localhost:3000", "https://*.nexuscore.com" })
public class AuthController {

        private final AuthService authService;

        @PostMapping("/login")
        @Operation(summary = "User authentication", description = "Authenticates user credentials and returns JWT tokens with user permissions")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful", content = @Content(schema = @Schema(implementation = AuthResponseDTOs.LoginResponse.class))),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", description = "Login successful - Password change required OR Temporary password sent"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "423", description = "Account locked due to failed attempts"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request format or tenant not resolved")
        })
        public ResponseEntity<ApiResponse<AuthResponseDTOs.LoginResponse>> login(
                        @Valid @RequestBody LoginRequestDTO loginRequest) {

                log.info("Login attempt for user: {}", loginRequest.getUsername());

                if (!TenantContext.isSet()) {
                        log.warn("Login attempt without tenant context for user: {}", loginRequest.getUsername());
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.failure("No se pudo resolver el tenant. Usa el subdominio correcto o ajusta el header."));
                }

                log.debug("Tenant context available for login: {}", TenantContext.getTenantId());

                try {
                        AuthResponseDTOs.LoginResponse response = authService.authenticate(loginRequest);

                        if (response.getIsFirstLogin()) {
                                return ResponseEntity.status(HttpStatus.ACCEPTED)
                                                .body(ApiResponse.success("Login successful - Password change required",
                                                                response));
                        }
                        return ResponseEntity.ok(ApiResponse.success("Login successful", response));

                } catch (TemporaryPasswordSentException e) {
                        log.info("Temporary password sent for user: {}", loginRequest.getUsername());
                        return ResponseEntity.status(HttpStatus.ACCEPTED)
                                        .body(ApiResponse.success(e.getMessage(), null));
                }
        }

        @PostMapping("/refresh-token")
        @Operation(summary = "Refresh JWT token", description = "Generates a new access token using a valid refresh token")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid or expired refresh token"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request format")
        })
        public ResponseEntity<ApiResponse<AuthResponseDTOs.RefreshTokenResponse>> refreshToken(
                        @Valid @RequestBody RefreshTokenRequestDTO refreshRequest) {
                log.info("Token refresh requested");
                AuthResponseDTOs.RefreshTokenResponse response = authService.refreshToken(refreshRequest);
                return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
        }

        @PostMapping("/change-password")
        @Operation(summary = "Change user password", description = "Changes user password after validating current password and security requirements")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid password format or requirements not met"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Current password is incorrect"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "User not authenticated")
        })
        public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequestDTO request,
                        Authentication auth) {
                String username = auth.getName();
                log.info("Password change requested for user: {}", username);
                authService.changePassword(username, request);
                return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
        }

        @PostMapping("/reset-password-request")
        @Operation(summary = "Request password reset", description = "Initiates password reset process by sending reset email to user")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Reset email sent (if user exists)"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request format or tenant not resolved")
        })
        public ResponseEntity<ApiResponse<Void>> requestPasswordReset(
                        @Valid @RequestBody ResetPasswordRequestDTO request) {
                log.info("Password reset requested for: {}", request.getUsernameOrEmail());
                
                if (!TenantContext.isSet()) {
                        log.warn("Password reset attempt without tenant context for: {}", request.getUsernameOrEmail());
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.failure("No se pudo resolver el tenant. Usa el subdominio correcto o ajusta el header."));
                }
                
                authService.initiatePasswordReset(request.getUsernameOrEmail());
                return ResponseEntity.ok(
                                ApiResponse.success("If the user exists, a password reset email has been sent", null));
        }

        @PostMapping("/reset-password")
        @Operation(summary = "Complete password reset", description = "Completes password reset process using valid reset token")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password reset successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid or expired reset token"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "New password doesn't meet security requirements")
        })
        public ResponseEntity<ApiResponse<Void>> completePasswordReset(
                        @Valid @RequestBody CompleteResetPasswordDTO request) {
                log.info("Password reset completion requested");
                authService.completePasswordReset(request);
                return ResponseEntity.ok(ApiResponse.success("Password reset successfully", null));
        }

        @PostMapping("/unlock-account/{username}")
        @Operation(summary = "Unlock user account", description = "Manually unlocks a locked user account (admin only)")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account unlocked successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Insufficient permissions")
        })
        public ResponseEntity<ApiResponse<Void>> unlockAccount(@PathVariable String username, Authentication auth) {
                log.info("Account unlock requested for user: {} by admin: {}", username, auth.getName());
                authService.unlockAccount(username);
                return ResponseEntity.ok(ApiResponse.success("Account unlocked successfully", null));
        }

        @GetMapping("/me")
        @Operation(summary = "Get current user info", description = "Retrieves current authenticated user information and permissions")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User information retrieved successfully"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
        })
        public ResponseEntity<ApiResponse<AuthResponseDTOs.UserInfoResponse>> getCurrentUser(Authentication auth) {
                String username = auth.getName();
                log.debug("User info requested for: {}", username);
                AuthResponseDTOs.UserInfoResponse userInfo = authService.getCurrentUserInfo(username);
                return ResponseEntity.ok(ApiResponse.success("User information retrieved successfully", userInfo));
        }

        @PostMapping("/logout")
        @Operation(summary = "User logout", description = "Logs out current user by invalidating JWT tokens")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logout successful"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
        })
        public ResponseEntity<ApiResponse<Void>> logout(Authentication auth) {
                String username = auth.getName();
                log.info("Logout requested for user: {}", username);
                authService.logout(username);
                return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
        }
}