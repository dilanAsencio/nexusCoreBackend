package com.nexuscore.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Response DTOs for Public Authentication operations.
 */
public class PublicAuthResponseDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Response for user registration")
    public static class RegisterResponse {

        @Schema(description = "Operation success status", example = "true")
        @JsonProperty("success")
        private Boolean success;

        @Schema(description = "Response message", example = "Registro exitoso. Revisa tu correo para verificar tu cuenta.")
        @JsonProperty("message")
        private String message;

        @Schema(description = "Indicates if email verification is required", example = "true")
        @JsonProperty("requires_email_verification")
        @Builder.Default
        private Boolean requiresEmailVerification = true;

        @Schema(description = "Verification token expiry in minutes", example = "30")
        @JsonProperty("verification_expiry_minutes")
        private Integer verificationExpiryMinutes;

        @Schema(description = "Registration timestamp")
        @JsonProperty("timestamp")
        private Instant timestamp;

        @Schema(description = "Additional instructions")
        @JsonProperty("instructions")
        private String instructions;

        public static RegisterResponse success(String message, Integer expiryMinutes) {
            return RegisterResponse.builder()
                    .success(true)
                    .message(message)
                    .requiresEmailVerification(true)
                    .verificationExpiryMinutes(expiryMinutes)
                    .instructions("Revisa tu bandeja de entrada y sigue las instrucciones para activar tu cuenta.")
                    .timestamp(Instant.now())
                    .build();
        }

        public static RegisterResponse failure(String message) {
            return RegisterResponse.builder()
                    .success(false)
                    .message(message)
                    .timestamp(Instant.now())
                    .build();
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Response for email verification")
    public static class VerifyEmailResponse {

        @Schema(description = "Operation success status", example = "true")
        @JsonProperty("success")
        private Boolean success;

        @Schema(description = "Response message", example = "¡Cuenta verificada exitosamente!")
        @JsonProperty("message")
        private String message;

        @Schema(description = "Verification timestamp")
        @JsonProperty("timestamp")
        private Instant timestamp;

        @Schema(description = "Indicates if user can now login", example = "true")
        @JsonProperty("can_login")
        @Builder.Default
        private Boolean canLogin = true;

        @Schema(description = "Next steps for the user")
        @JsonProperty("next_steps")
        private String nextSteps;

        public static VerifyEmailResponse success(String message) {
            return VerifyEmailResponse.builder()
                    .success(true)
                    .message(message)
                    .canLogin(true)
                    .nextSteps("Ya puedes iniciar sesión con tus credenciales.")
                    .timestamp(Instant.now())
                    .build();
        }

        public static VerifyEmailResponse failure(String message) {
            return VerifyEmailResponse.builder()
                    .success(false)
                    .message(message)
                    .canLogin(false)
                    .timestamp(Instant.now())
                    .build();
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Response for login operations")
    public static class LoginResponse {

        @Schema(description = "Operation success status", example = "true")
        @JsonProperty("success")
        private Boolean success;

        @Schema(description = "Response message")
        @JsonProperty("message")
        private String message;

        @Schema(description = "JWT access token")
        @JsonProperty("access_token")
        private String accessToken;

        @Schema(description = "JWT refresh token")
        @JsonProperty("refresh_token")
        private String refreshToken;

        @Schema(description = "Token type", example = "Bearer")
        @JsonProperty("token_type")
        @Builder.Default
        private String tokenType = "Bearer";

        @Schema(description = "Token expiry in seconds", example = "3600")
        @JsonProperty("expires_in")
        private Long expiresIn;

        @Schema(description = "User information")
        @JsonProperty("user")
        private UserInfo user;

        @Schema(description = "Login timestamp")
        @JsonProperty("timestamp")
        private Instant timestamp;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class UserInfo {
            @JsonProperty("id")
            private String id;

            @JsonProperty("username")
            private String username;

            @JsonProperty("email")
            private String email;

            @JsonProperty("first_name")
            private String firstName;

            @JsonProperty("last_name")
            private String lastName;

            @Schema(description = "List of roles assigned to the user", example = "[\"ROLE_ADMIN\", \"ROLE_USER\"]")
            @JsonProperty("roles")
            private List<String> roles;

            @Schema(description = "List of granted permissions (optional)", example = "[\"USER_READ\", \"USER_WRITE\"]")
            @JsonProperty("permissions")
            private List<String> permissions;

            @JsonProperty("email_verified")
            private Boolean emailVerified;

            @JsonProperty("requires_password_change")
            private Boolean requiresPasswordChange;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Generic success/error response")
    public static class GenericResponse {

        @Schema(description = "Operation success status", example = "true")
        @JsonProperty("success")
        private Boolean success;

        @Schema(description = "Response message")
        @JsonProperty("message")
        private String message;

        @Schema(description = "Operation timestamp")
        @JsonProperty("timestamp")
        private Instant timestamp;

        @Schema(description = "Additional data")
        @JsonProperty("data")
        private Map<String, Object> data;

        public static GenericResponse success(String message) {
            return GenericResponse.builder()
                    .success(true)
                    .message(message)
                    .timestamp(Instant.now())
                    .build();
        }

        public static GenericResponse success(String message, Map<String, Object> data) {
            return GenericResponse.builder()
                    .success(true)
                    .message(message)
                    .data(data)
                    .timestamp(Instant.now())
                    .build();
        }

        public static GenericResponse failure(String message) {
            return GenericResponse.builder()
                    .success(false)
                    .message(message)
                    .timestamp(Instant.now())
                    .build();
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Response for password recovery operations")
    public static class PasswordRecoveryResponse {

        @Schema(description = "Operation success status", example = "true")
        @JsonProperty("success")
        private Boolean success;

        @Schema(description = "Response message")
        @JsonProperty("message")
        private String message;

        @Schema(description = "Recovery token expiry in minutes", example = "30")
        @JsonProperty("recovery_expiry_minutes")
        private Integer recoveryExpiryMinutes;

        @Schema(description = "Request timestamp")
        @JsonProperty("timestamp")
        private Instant timestamp;

        public static PasswordRecoveryResponse success() {
            return PasswordRecoveryResponse.builder()
                    .success(true)
                    .message("Si el correo existe, recibirás instrucciones para recuperar tu contraseña.")
                    .recoveryExpiryMinutes(30)
                    .timestamp(Instant.now())
                    .build();
        }

        public static PasswordRecoveryResponse failure(String message) {
            return PasswordRecoveryResponse.builder()
                    .success(false)
                    .message(message)
                    .timestamp(Instant.now())
                    .build();
        }
    }
}