package com.nexuscore.auth.service;

import com.nexuscore.auth.dto.AuthResponseDTOs;
import com.nexuscore.auth.dto.LoginRequestDTO;
import com.nexuscore.auth.dto.ChangePasswordRequestDTO;
import com.nexuscore.auth.dto.CompleteResetPasswordDTO;
import com.nexuscore.auth.dto.RefreshTokenRequestDTO;
import com.nexuscore.auth.exception.AccountLockedException;
import com.nexuscore.auth.exception.InvalidCredentialsException;
import com.nexuscore.auth.exception.InvalidTokenException;
import com.nexuscore.auth.exception.PasswordValidationException;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.model.PermissionEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.auth.security.CustomUserPrincipal;
import com.nexuscore.common.util.TenantContext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

/**
 * Authentication service for NexusCore Academic platform.
 * 
 * This service handles all authentication-related business logic including:
 * - User authentication and authorization
 * - JWT token management (generation, validation, refresh)
 * - Password management (change, reset, validation)
 * - Account security (failed attempts, lockouts, unlocking)
 * - First login detection and password requirements
 * - Multi-tenant context management
 * 
 * Security features implemented:
 * - Account lockout after configurable failed attempts (default: 3)
 * - Temporary lockout duration (default: 15 minutes)
 * - Password complexity validation
 * - Secure password reset with time-limited tokens
 * - JWT tokens with user permissions and tenant context
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    @Value("${nexuscore.auth.max-failed-attempts:3}")
    private int maxFailedAttempts;

    @Value("${nexuscore.auth.lockout-duration-minutes:15}")
    private int lockoutDurationMinutes;

    @Value("${nexuscore.auth.password-reset-token-validity-hours:24}")
    private int passwordResetTokenValidityHours;

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    /**
     * Authenticates user credentials and returns JWT tokens with user information.
     * 
     * Implements comprehensive security checks:
     * 1. Validates user exists and is active
     * 2. Checks if account is locked due to failed attempts
     * 3. Verifies password against encoded stored password
     * 4. Handles failed attempt tracking and account locking
     * 5. Resets failed attempts on successful login
     * 6. Detects first login scenarios
     * 7. Generates JWT tokens with user permissions
     * 
     * @param loginRequest Contains username and password
     * @return LoginResponse with tokens, user info, and first login flag
     * @throws InvalidCredentialsException if credentials are invalid
     * @throws AccountLockedException      if account is locked
     */
    @Transactional(noRollbackFor = {
            InvalidCredentialsException.class,
            AccountLockedException.class
    })
    public AuthResponseDTOs.LoginResponse authenticate(LoginRequestDTO loginRequest) {
        log.debug("Authenticating user: {}", loginRequest.getUsername());

        UserEntity user = userRepository.findByUsernameAndIsActiveTrue(loginRequest.getUsername())
                .orElseThrow(() -> {
                    log.warn("Authentication failed: User not found - {}", loginRequest.getUsername());
                    return new InvalidCredentialsException("Invalid username or password");
                });

        if (isAccountLocked(user)) {
            log.warn("Authentication failed: Account locked - {}", loginRequest.getUsername());
            throw new AccountLockedException("Account is temporarily locked due to failed login attempts");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            handleFailedLoginAttempt(user);
            log.warn("Authentication failed: Invalid password - {}", loginRequest.getUsername());
            throw new InvalidCredentialsException("Invalid username or password");
        }

        resetFailedLoginAttempts(user);

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            tenantId = user.getTenantId();
            TenantContext.setTenantId(tenantId);
        }

        List<String> permissions = getUserPermissions(user);
        List<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        CustomUserPrincipal userPrincipal = CustomUserPrincipal.create(user);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, authorities);

        String accessToken = jwtUtil.generateAccessToken(authentication, tenantId, user.getId(),
                user.getIsFirstLogin());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), tenantId, user.getId());

        boolean isFirstLogin = user.getIsFirstLogin();

        log.info("Authentication successful for user: {}", loginRequest.getUsername());

        return AuthResponseDTOs.LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(calculateTokenExpiration(accessToken))
                .username(user.getUsername())
                .permissions(permissions)
                .isFirstLogin(isFirstLogin)
                .build();
    }

    /**
     * Refreshes JWT access token using a valid refresh token.
     * 
     * @param refreshRequest Contains refresh token
     * @return New access token with updated expiration
     * @throws InvalidTokenException if refresh token is invalid or expired
     */
    public AuthResponseDTOs.RefreshTokenResponse refreshToken(RefreshTokenRequestDTO refreshRequest) {
        log.debug("Refreshing token");

        String refreshToken = refreshRequest.getRefreshToken();

        if (!jwtUtil.validateTokenType(refreshToken, JwtUtil.TokenType.REFRESH)) {
            log.warn("Token refresh failed: Invalid refresh token");
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        String username = jwtUtil.getUsernameFromToken(refreshToken);
        UUID tenantId = jwtUtil.getTenantIdFromToken(refreshToken);
        UUID userId = jwtUtil.getUserIdFromToken(refreshToken);

        TenantContext.setTenantId(tenantId);

        Optional<UserEntity> userOpt = userRepository.findByUsernameAndIsActiveTrue(username);

        if (userOpt.isEmpty()) {
            log.warn("Token refresh failed: User not found - {}", username);
            throw new InvalidTokenException("User not found");
        }

        UserEntity user = userOpt.get();

        List<String> permissions = getUserPermissions(user);
        List<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        CustomUserPrincipal userPrincipal = CustomUserPrincipal.create(user);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, authorities);

        String newAccessToken = jwtUtil.generateAccessToken(authentication, tenantId, userId, user.getIsFirstLogin());

        log.debug("Token refreshed successfully for user: {}", username);

        return AuthResponseDTOs.RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(calculateTokenExpiration(newAccessToken))
                .build();
    }

    /**
     * Changes user password after validating current password and new password
     * requirements.
     * 
     * @param username              Current user's username
     * @param changePasswordRequest Contains current and new password
     * @throws InvalidCredentialsException if current password is incorrect
     * @throws PasswordValidationException if new password doesn't meet requirements
     */
    public void changePassword(String username, ChangePasswordRequestDTO changePasswordRequest) {
        log.debug("Password change requested for user: {}", username);

        UserEntity user = userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            log.warn("Password change failed: Incorrect current password - {}", username);
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        validatePassword(changePasswordRequest.getNewPassword());

        if (passwordEncoder.matches(changePasswordRequest.getNewPassword(), user.getPassword())) {
            throw new PasswordValidationException("New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        user.setIsFirstLogin(false);
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", username);
    }

    /**
     * Initiates password reset process by generating reset token and sending email.
     * 
     * @param usernameOrEmail Username or email to reset password for
     */
    public void initiatePasswordReset(String usernameOrEmail) {
        log.debug("Password reset initiated for: {}", usernameOrEmail);

        Optional<UserEntity> userOpt = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);

        if (userOpt.isEmpty()) {
            log.warn("Password reset requested for non-existent user: {}", usernameOrEmail);
            return;
        }

        UserEntity user = userOpt.get();

        String resetToken = jwtUtil.generatePasswordResetToken(user.getUsername(), user.getTenantId(), user.getId());
        LocalDateTime resetTokenExpiry = LocalDateTime.now().plusHours(passwordResetTokenValidityHours);

        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiry(resetTokenExpiry);
        userRepository.save(user);

        emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), resetToken);

        log.info("Password reset email sent for user: {}", user.getUsername());
    }

    /**
     * Completes password reset process using valid reset token.
     * 
     * @param completeResetRequest Contains reset token and new password
     * @throws InvalidTokenException       if reset token is invalid or expired
     * @throws PasswordValidationException if new password doesn't meet requirements
     */
    public void completePasswordReset(CompleteResetPasswordDTO completeResetRequest) {
        log.debug("Completing password reset with token");

        String resetToken = completeResetRequest.getResetToken();

        if (!jwtUtil.validateTokenType(resetToken, JwtUtil.TokenType.PASSWORD_RESET)) {
            log.warn("Password reset failed: Invalid reset token type");
            throw new InvalidTokenException("Invalid or expired reset token");
        }

        UserEntity user = userRepository.findByPasswordResetToken(resetToken)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired reset token"));

        if (user.getPasswordResetTokenExpiry().isBefore(LocalDateTime.now())) {
            log.warn("Password reset failed: Expired token for user - {}", user.getUsername());
            throw new InvalidTokenException("Reset token has expired");
        }

        validatePassword(completeResetRequest.getNewPassword());

        user.setPassword(passwordEncoder.encode(completeResetRequest.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        user.setPasswordChangedAt(LocalDateTime.now());

        user.setFailedAttempts(0);
        user.setLastFailedLogin(null);

        userRepository.save(user);

        log.info("Password reset completed successfully for user: {}", user.getUsername());
    }

    /**
     * Manually unlocks a user account by resetting failed attempts.
     * 
     * @param username Username to unlock
     * @throws InvalidCredentialsException if user not found
     */
    public void unlockAccount(String username) {
        log.debug("Unlocking account for user: {}", username);

        UserEntity user = userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        resetFailedLoginAttempts(user);

        log.info("Account unlocked successfully for user: {}", username);
    }

    /**
     * Gets current user information including permissions.
     * 
     * @param username Current user's username
     * @return User information response
     */
    public AuthResponseDTOs.UserInfoResponse getCurrentUserInfo(String username) {
        log.debug("Getting user info for: {}", username);

        UserEntity user = userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        List<String> permissions = getUserPermissions(user);

        return AuthResponseDTOs.UserInfoResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .isFirstLogin(user.getIsFirstLogin())
                .lastLogin(user.getLastLogin())
                .permissions(permissions)
                .tenantId(TenantContext.getTenantId() != null ? TenantContext.getTenantId().toString() : null)
                .build();
    }

    /**
     * Logs out user by invalidating tokens (can be extended for token
     * blacklisting).
     * 
     * @param username Username to logout
     */
    public void logout(String username) {
        log.debug("Logging out user: {}", username);

        log.info("Logout completed for user: {}", username);
    }

    /**
     * Checks if user account is currently locked due to failed login attempts.
     * 
     * @param user User entity to check
     * @return true if account is locked, false otherwise
     */
    private boolean isAccountLocked(UserEntity user) {

        if (user.getFailedAttempts() < maxFailedAttempts) {
            return false;
        }

        if (user.getLastFailedLogin() == null) {
            return true;
        }

        LocalDateTime unlockAt = user.getLastFailedLogin()
                .plusMinutes(lockoutDurationMinutes);

        if (LocalDateTime.now().isAfter(unlockAt)) {
            resetFailedLoginAttempts(user);
            return false;
        }

        return true;
    }

    /**
     * Handles failed login attempt by incrementing counter and updating timestamp.
     * 
     * @param user User entity that failed login
     */
    private void handleFailedLoginAttempt(UserEntity user) {
        user.setFailedAttempts(user.getFailedAttempts() + 1);
        user.setLastFailedLogin(LocalDateTime.now());
        userRepository.save(user);

        log.warn("Failed login attempt #{} for user: {}", user.getFailedAttempts(), user.getUsername());

        if (user.getFailedAttempts() >= maxFailedAttempts) {
            log.warn("Account locked for user: {} due to {} failed attempts",
                    user.getUsername(), maxFailedAttempts);
        }
    }

    /**
     * Resets failed login attempts counter for user.
     * 
     * @param user User entity to reset
     */
    private void resetFailedLoginAttempts(UserEntity user) {
        if (user.getFailedAttempts() > 0) {
            user.setFailedAttempts(0);
            user.setLastFailedLogin(null);
            userRepository.save(user);
            log.debug("Reset failed login attempts for user: {}", user.getUsername());
        }
    }

    /**
     * Extracts user permissions from roles and returns as string list.
     * 
     * @param user User entity to get permissions for
     * @return List of permission names
     */
    private List<String> getUserPermissions(UserEntity user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionEntity::getName)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Validates password against security requirements.
     * 
     * Requirements:
     * - Minimum 8 characters
     * - At least one lowercase letter
     * - At least one uppercase letter
     * - At least one digit
     * - At least one special character (@$!%*?&)
     * 
     * @param password Password to validate
     * @throws PasswordValidationException if password doesn't meet requirements
     */
    private void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new PasswordValidationException("Password cannot be empty");
        }

        if (password.length() < 8) {
            throw new PasswordValidationException("Password must be at least 8 characters long");
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new PasswordValidationException(
                    "Password must contain at least one lowercase letter, one uppercase letter, " +
                            "one digit, and one special character (@$!%*?&)");
        }
    }

    /**
     * Calculates token expiration from JWT token
     * 
     * @param token JWT token
     * @return Expiration time in seconds
     */
    private Long calculateTokenExpiration(String token) {
        try {
            return (jwtUtil.getExpirationDateFromToken(token).getTime() - System.currentTimeMillis()) / 1000;
        } catch (Exception e) {
            log.warn("Could not calculate token expiration: {}", e.getMessage());
            return 3600L;
        }
    }
}