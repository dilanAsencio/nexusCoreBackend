package com.nexuscore.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Container class for authentication response DTOs
 * 
 * This class contains all DTOs used for authentication-related responses
 * including login responses, token refresh, user information, and operation results.
 */
public class AuthResponseDTOs {

    /**
     * Login response DTO containing authentication tokens and user information
     * 
     * This DTO is returned after successful authentication and contains
     * all necessary information for the client to maintain an authenticated session.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {

        /**
         * JWT access token for API authentication
         * Short-lived token used for authenticating API requests.
         */
        private String accessToken;

        /**
         * JWT refresh token for token renewal
         * Longer-lived token used to obtain new access tokens.
         */
        private String refreshToken;

        /**
         * Token type (typically "Bearer")
         * Indicates the type of token for the Authorization header.
         */
        @Builder.Default
        private String tokenType = "Bearer";

        /**
         * Access token expiration time in seconds
         * Time until the access token expires.
         */
        private Long expiresIn;

        /**
         * Username of the authenticated user
         * Used for display and identification purposes.
         */
        private String username;

        /**
         * List of permissions granted to the user
         * Can be used by frontend for feature toggling and access control.
         */
        private List<String> permissions;

        /**
         * Indicates if this is the user's first login
         * When true, the client should prompt for password change.
         */
        private Boolean isFirstLogin;

        private Boolean isPasswordChangeRequired;
    }

    /**
     * Token refresh response DTO
     * 
     * Returned when successfully refreshing an access token using a refresh token.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshTokenResponse {

        /**
         * New JWT access token
         */
        private String accessToken;

        /**
         * Token type (typically "Bearer")
         */
        @Builder.Default
        private String tokenType = "Bearer";

        /**
         * New access token expiration time in seconds
         */
        private Long expiresIn;

        /**
         * Optional new refresh token
         * Provided if refresh token rotation is enabled.
         */
        private String refreshToken;
    }

    /**
     * User info response DTO
     * 
     * Contains current user information for authenticated requests.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfoResponse {

        /**
         * Username
         */
        private String username;

        /**
         * Email address
         */
        private String email;

        /**
         * Indicates if this is the user's first login
         */
        private Boolean isFirstLogin;

        /**
         * Last login timestamp
         */
        private LocalDateTime lastLogin;

        /**
         * List of permissions granted to the user
         */
        private List<String> permissions;

        /**
         * Current tenant ID for multi-tenant context
         */
        private String tenantId;
    }

    /**
     * User profile response DTO
     * 
     * Contains comprehensive user profile information for authenticated requests.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserProfileResponse {

        /**
         * User information
         */
        private UserInfo user;

        /**
         * Tenant information
         */
        private TenantInfo tenant;

        /**
         * User's roles in the current tenant
         */
        private List<String> roles;

        /**
         * User's permissions in the current tenant
         */
        private List<String> permissions;

        /**
         * Account status information
         */
        private AccountStatus accountStatus;
    }

    /**
     * Generic authentication response for operations like password change
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthOperationResponse {

        /**
         * Success indicator
         */
        private Boolean success;

        /**
         * Response message
         */
        private String message;

        /**
         * Timestamp of the operation
         */
        private Instant timestamp;

        /**
         * Additional data if needed
         */
        private Object data;
    }

    /**
     * User information DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {

        /**
         * User's unique identifier
         */
        private UUID id;

        /**
         * Username
         */
        private String username;

        /**
         * Email address
         */
        private String email;

        /**
         * First name
         */
        private String firstName;

        /**
         * Last name
         */
        private String lastName;

        /**
         * Full name (computed)
         */
        private String fullName;

        /**
         * Email verification status
         */
        private Boolean emailVerified;

        /**
         * Account creation timestamp
         */
        private Instant createdAt;

        /**
         * Last login timestamp
         */
        private Instant lastLogin;
    }

    /**
     * Tenant information DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TenantInfo {

        /**
         * Tenant's unique identifier
         */
        private UUID id;

        /**
         * Tenant name
         */
        private String name;

        /**
         * Tenant subdomain
         */
        private String subdomain;

        /**
         * Tenant plan type
         */
        private String planType;

        /**
         * Subscription status
         */
        private Boolean subscriptionActive;
    }

    /**
     * Account status information DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountStatus {

        /**
         * Whether account is active
         */
        private Boolean active;

        /**
         * Whether account is locked
         */
        private Boolean locked;

        /**
         * Whether this is first login
         */
        private Boolean firstLogin;

        /**
         * Number of failed login attempts
         */
        private Integer failedAttempts;

        /**
         * Whether email is verified
         */
        private Boolean emailVerified;

        /**
         * Account locked until timestamp (if locked)
         */
        private Instant lockedUntil;
    }
}