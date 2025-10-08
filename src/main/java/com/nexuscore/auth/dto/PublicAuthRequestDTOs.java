package com.nexuscore.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

/**
 * Additional DTOs for public authentication operations.
 */
public class PublicAuthRequestDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ToString(exclude = {"password"})
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Login request for public users")
    public static class LoginRequest {

        @Schema(description = "Username or email", example = "johndoe", required = true)
        @NotBlank(message = "Username or email is required")
        @JsonProperty("username")
        private String username;

        @Schema(description = "User password", example = "P@ssw0rd!", required = true)
        @NotBlank(message = "Password is required")
        @JsonProperty("password")
        private String password;

        @Schema(description = "Remember me option", example = "false")
        @JsonProperty("remember_me")
        @Builder.Default
        private Boolean rememberMe = false;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Token refresh request")
    public static class RefreshTokenRequest {

        @Schema(description = "Refresh token", required = true)
        @NotBlank(message = "Refresh token is required")
        @JsonProperty("refresh_token")
        private String refreshToken;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Forgot password request")
    public static class ForgotPasswordRequest {

        @Schema(description = "User email address", example = "user@example.com", required = true)
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @JsonProperty("email")
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ToString(exclude = {"newPassword", "confirmPassword"})
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Reset password request")
    public static class ResetPasswordRequest {

        @Schema(description = "Password reset token", required = true)
        @NotBlank(message = "Reset token is required")
        @JsonProperty("reset_token")
        private String resetToken;

        @Schema(description = "New password", example = "NewP@ssw0rd!", required = true)
        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        @JsonProperty("new_password")
        private String newPassword;

        @Schema(description = "Confirm new password", example = "NewP@ssw0rd!", required = true)
        @NotBlank(message = "Password confirmation is required")
        @JsonProperty("confirm_password")
        private String confirmPassword;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ToString(exclude = {"currentPassword", "newPassword", "confirmPassword"})
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Change password request")
    public static class ChangePasswordRequest {

        @Schema(description = "Current password", required = true)
        @NotBlank(message = "Current password is required")
        @JsonProperty("current_password")
        private String currentPassword;

        @Schema(description = "New password", example = "NewP@ssw0rd!", required = true)
        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        @JsonProperty("new_password")
        private String newPassword;

        @Schema(description = "Confirm new password", example = "NewP@ssw0rd!", required = true)
        @NotBlank(message = "Password confirmation is required")
        @JsonProperty("confirm_password")
        private String confirmPassword;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Update profile request")
    public static class UpdateProfileRequest {

        @Schema(description = "User email", example = "ed8142e3-aeee-4e61-ace9-50e3b1041353")
        @JsonProperty("user_email")
        @Email
        private String userEmail;

        @Schema(description = "First name", example = "John")
        @Size(max = 100, message = "First name cannot exceed 100 characters")
        @JsonProperty("first_name")
        private String firstName;

        @Schema(description = "Last name", example = "Doe")
        @Size(max = 100, message = "Last name cannot exceed 100 characters")
        @JsonProperty("last_name")
        private String lastName;

        @Schema(description = "Phone number", example = "+57-300-123-4567")
        @Size(max = 50, message = "Phone cannot exceed 50 characters")
        @JsonProperty("phone")
        private String phone;

        @Schema(description = "Mobile phone number", example = "+57-300-123-4567")
        @Size(max = 50, message = "Mobile phone cannot exceed 50 characters")
        @JsonProperty("mobile_phone")
        private String mobilePhone;

        @Schema(description = "Date of birth", example = "1990-01-01")
        @JsonProperty("date_of_birth")
        private LocalDate dateOfBirth;

        @Schema(description = "Gender", example = "M")
        @Size(max = 20, message = "Gender cannot exceed 20 characters")
        @JsonProperty("gender")
        private String gender;

        @Schema(description = "Profile photo URL")
        @JsonProperty("profile_photo_url")
        private String profilePhotoUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "User profile information")
    public static class UserProfile {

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

        @JsonProperty("full_name")
        private String fullName;

        @JsonProperty("document_type")
        private String documentType;

        @JsonProperty("document_number")
        private String documentNumber;

        @JsonProperty("phone")
        private String phone;

        @JsonProperty("mobile_phone")
        private String mobilePhone;

        @JsonProperty("date_of_birth")
        private LocalDate dateOfBirth;

        @JsonProperty("gender")
        private String gender;

        @JsonProperty("email_verified")
        private Boolean emailVerified;

        @JsonProperty("profile_photo_url")
        private String profilePhotoUrl;

        @JsonProperty("account_status")
        private String accountStatus;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("last_login_at")
        private String lastLoginAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Approved account information")
    public static class ApprovedAccount {
        @Schema(description = "User first name", example = "Jhon")
        @JsonProperty("first_name")
        private String firstName;

        @Schema(description = "User email", example = "jhon.doe@mail.com")
        @JsonProperty("user_email")
        @Email
        private String userEmail;

        @Schema(description = "Rejection reason", example = "rejection reason")
        @JsonProperty("rejection_reason")
        private String rejectionReason;
    }
}
