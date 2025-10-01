package com.nexuscore.auth.controller;

import com.nexuscore.auth.dto.PublicAuthRequestDTOs;
import com.nexuscore.auth.dto.PublicAuthResponseDTOs;
import com.nexuscore.auth.dto.PublicUserRegisterRequestDto;
import com.nexuscore.auth.exception.InvalidTokenException;
import com.nexuscore.auth.exception.InvalidUserException;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.auth.service.*;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.exception.ApiResponse;
import com.nexuscore.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/public/auth")
@RequiredArgsConstructor
@Tag(name = "Public Authentication", description = "Authentication and registration for parents, tutors, and students")
public class PublicAuthController {

    private final PublicAuthenticationService publicAuthenticationService;
    private final EmailService emailService;
    private final PublicPasswordRecoveryService publicPasswordRecoveryService;
    private final EmailVerificationService emailVerificationService;
    private final PublicUserProfileService publicUserProfileService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final RedisTemplate<String, String> redisTemplate;

    @PostMapping("/register")
    @Operation(summary = "Register new parent/tutor user", description = "Register a new parent user with email verification")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", description = "Registration successful, email verification required", content = @Content(schema = @Schema(implementation = PublicAuthResponseDTOs.RegisterResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "User already exists"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many registration attempts")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.RegisterResponse>> register(
            @Valid @RequestBody PublicUserRegisterRequestDto registerRequestDto) {

        if (!TenantContext.isSet()) {
            log.warn("Registration attempt without tenant context for user: {}", registerRequestDto.getUsername());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("Tenant no válido. Verifica la configuración del dominio."));
        }

        try {
            PublicAuthResponseDTOs.RegisterResponse response = publicAuthenticationService.publicRegister(registerRequestDto);

            if (response.getSuccess()) {
                return ResponseEntity.status(HttpStatus.ACCEPTED)
                        .body(ApiResponse.success("Registro exitoso", response));
            } else {
                HttpStatus status = response.getMessage().contains("ya existe") ?
                        HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status)
                        .body(ApiResponse.failure(response.getMessage()));
            }

        } catch (InvalidUserException e) {
            log.warn("Registration failed for {}: {}", registerRequestDto.getUsername(), e.getMessage());
            HttpStatus status = e.getMessage().toLowerCase().contains("ya existe") ||
                    e.getMessage().toLowerCase().contains("demasiados intentos") ?
                    HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected registration error for {}", registerRequestDto.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor. Por favor intenta más tarde."));
        }
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email address", description = "Verify user email with token to activate account")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Email verified successfully", content = @Content(schema = @Schema(implementation = PublicAuthResponseDTOs.VerifyEmailResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid or expired token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token validation failed")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.VerifyEmailResponse>> verifyEmail(
            @Parameter(description = "Email verification token", required = true)
            @RequestParam("token") String token) {

        if (!TenantContext.isSet()) {
            log.warn("Email verification attempt without tenant context");
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("Tenant no válido."));
        }

        try {
            PublicAuthResponseDTOs.VerifyEmailResponse response = emailVerificationService.verifyEmail(token);

            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.success("Verificación exitosa", response));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.failure(response.getMessage()));
            }

        } catch (InvalidTokenException e) {
            log.warn("Invalid verification token: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Verification error for token: {}", token, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend email verification", description = "Resend verification email for unverified users")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Verification email resent"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid email or already verified"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many resend requests")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.GenericResponse>> resendVerification(
            @Parameter(description = "Email address", required = true)
            @RequestParam("email") String email) {

        if (!TenantContext.isSet()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("Tenant no válido."));
        }

        try {
            PublicAuthResponseDTOs.GenericResponse result = emailVerificationService.resendVerificationEmail(email);
            return ResponseEntity.ok(ApiResponse.success("Verificacion enviada nuevamente", null));

        } catch (InvalidUserException e) {
            HttpStatus status = e.getMessage().contains("Demasiados") ?
                    HttpStatus.TOO_MANY_REQUESTS : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Resend verification error for email: {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    // ======================== NUEVOS ENDPOINTS ========================

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and generate access tokens")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = PublicAuthResponseDTOs.LoginResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "423", description = "Account locked"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many login attempts")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.LoginResponse>> login(
            @Valid @RequestBody PublicAuthRequestDTOs.LoginRequest loginRequest) {

        if (!TenantContext.isSet()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("Tenant no válido."));
        }

        try {
            PublicAuthResponseDTOs.LoginResponse response = publicAuthenticationService.login(loginRequest);
            return ResponseEntity.ok(ApiResponse.success("Login exitoso", response));

        } catch (InvalidUserException e) {
            HttpStatus status = e.getMessage().contains("bloqueada") ? HttpStatus.LOCKED :
                    e.getMessage().contains("Demasiados") ? HttpStatus.TOO_MANY_REQUESTS :
                            HttpStatus.UNAUTHORIZED;
            return ResponseEntity.status(status)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Login error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh access token", description = "Generate new access token using refresh token")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid refresh token")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.LoginResponse>> refreshToken(
            @Valid @RequestBody PublicAuthRequestDTOs.RefreshTokenRequest request) {

        try {
            PublicAuthResponseDTOs.LoginResponse response = publicAuthenticationService.refreshToken(request);
            return ResponseEntity.ok(ApiResponse.success("Token renovado", response));

        } catch (InvalidTokenException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Token refresh error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password recovery", description = "Send password reset email to user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Recovery email sent (if email exists)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many recovery requests")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.PasswordRecoveryResponse>> forgotPassword(
            @Valid @RequestBody PublicAuthRequestDTOs.ForgotPasswordRequest request) {

        if (!TenantContext.isSet()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("Tenant no válido."));
        }

        try {
            PublicAuthResponseDTOs.PasswordRecoveryResponse response = publicPasswordRecoveryService.forgotPassword(request);
            return ResponseEntity.ok(ApiResponse.success("Solicitud procesada", response));

        } catch (InvalidUserException e) {
            HttpStatus status = e.getMessage().contains("Demasiados") ?
                    HttpStatus.TOO_MANY_REQUESTS : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Forgot password error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    //! The token comes from forgot-password. Stop doing token services.
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password with token", description = "Complete password recovery using reset token")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password reset successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid or expired token")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.GenericResponse>> resetPassword(
            @Valid @RequestBody PublicAuthRequestDTOs.ResetPasswordRequest request) {

        try {
            PublicAuthResponseDTOs.GenericResponse response = publicPasswordRecoveryService.resetPassword(request);
            return ResponseEntity.ok(ApiResponse.success("Contraseña restablecida", response));

        } catch (InvalidTokenException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (InvalidUserException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Reset password error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change user password", description = "Change password for authenticated user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid current password or password mismatch"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<ApiResponse<PublicAuthResponseDTOs.GenericResponse>> changePassword(
            @Valid @RequestBody PublicAuthRequestDTOs.ChangePasswordRequest request) {

        try {
            PublicAuthResponseDTOs.GenericResponse response = publicPasswordRecoveryService.changePassword(request);
            return ResponseEntity.ok(ApiResponse.success("Contraseña cambiada", response));

        } catch (InvalidUserException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Change password error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Get current user profile information")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<ApiResponse<PublicAuthRequestDTOs.UserProfile>> getUserProfile() {

        try {
            PublicAuthRequestDTOs.UserProfile profile = publicUserProfileService.getUserProfile();
            return ResponseEntity.ok(ApiResponse.success("Perfil obtenido", profile));

        } catch (InvalidUserException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Get profile error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PutMapping("/profile")
    @Operation(summary = "Update user profile", description = "Update current user profile information")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid profile data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<ApiResponse<PublicAuthRequestDTOs.UserProfile>> updateUserProfile(
            @Valid @RequestBody PublicAuthRequestDTOs.UpdateProfileRequest request) {

        try {
            PublicAuthRequestDTOs.UserProfile updatedProfile = publicUserProfileService.updateUserProfile(request);
            return ResponseEntity.ok(ApiResponse.success("Perfil actualizado", updatedProfile));

        } catch (InvalidUserException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure(e.getMessage()));
        } catch (Exception e) {
            log.error("Update profile error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logout user and invalidate tokens")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logout successful")
    })
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String token = (String) authentication.getCredentials();
            if (token != null) {
                String username = jwtUtil.getUsernameFromToken(token);
                UUID tenantId = TenantContext.getTenantId();

                userRepository.findByTenantIdAndUsername(tenantId, username)
                        .ifPresent(user -> {
                            String refreshKey = "refresh_token:" + user.getId();
                            redisTemplate.delete(refreshKey);
                        });

                // TODO: Add token to blacklist (if you have blacklist implementation)
                // jwtUtil.blacklistToken(token);
            }
            return ResponseEntity.ok(ApiResponse.success("Logout exitoso", null));

        } catch (Exception e) {
            log.error("Logout error", e);
            return ResponseEntity.ok(ApiResponse.success("Logout procesado", null));
        }
    }

    @PostMapping("/approved-account")
    @Operation(summary = "Approved account", description = "Send approved account email")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "send successful")
    })
    public ResponseEntity<ApiResponse<String>> ApprovedAccount(
            @Valid @RequestBody PublicAuthRequestDTOs.ApprovedAccount request) {

        try {
            emailService.sendApprovedAccountEmail(request.getFirstName(), request.getUserEmail());
            return ResponseEntity.ok(ApiResponse.success("Correo enviado!", null));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @PostMapping("/rejected-account")
    @Operation(summary = "Rejected account", description = "Send rejected account email")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "send successful")
    })
    public ResponseEntity<ApiResponse<String>> RejectedAccount(
            @Valid @RequestBody PublicAuthRequestDTOs.ApprovedAccount request) {

        try {
            emailService.sendRejectedAccountEmail(request.getFirstName(), request.getUserEmail(), request.getRejectionReason());
            return ResponseEntity.ok(ApiResponse.success("Correo enviado!", null));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("Error interno del servidor."));
        }
    }

    @ExceptionHandler(InvalidUserException.class)
    public ResponseEntity<ApiResponse<String>> handleInvalidUser(InvalidUserException e) {
        HttpStatus status = e.getMessage().contains("ya existe") ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(ApiResponse.failure(e.getMessage()));
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ApiResponse<String>> handleInvalidToken(InvalidTokenException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.failure(e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGenericException(Exception e) {
        log.error("Unexpected error in public auth controller", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure("Error interno del servidor."));
    }
}