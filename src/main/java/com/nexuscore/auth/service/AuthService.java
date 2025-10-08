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
import com.nexuscore.auth.exception.TemporaryPasswordSentException;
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

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

/**
 * Authentication service for NexusCore Academic platform.
 * 
 * This service handles all authentication-related business logic including:
 * - User authentication and authorization with multi-tenant support
 * - JWT token management (generation, validation, refresh)
 * - Password management (change, reset, validation)
 * - Account security (failed attempts, lockouts, unlocking)
 * - First login detection and password requirements
 * - Multi-tenant context management and validation
 * 
 * Security features implemented:
 * - Account lockout after configurable failed attempts (default: 3)
 * - Temporary lockout duration (default: 15 minutes)
 * - Password complexity validation
 * - Secure password reset with time-limited tokens
 * - JWT tokens with user permissions and tenant context
 * - Tenant isolation for all user operations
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
     * Implements comprehensive security checks with multi-tenant support:
     * 1. Validates tenant context is available
     * 2. Validates user exists and is active in the specific tenant
     * 3. Checks if account is locked due to failed attempts
     * 4. Verifies password against encoded stored password
     * 5. Handles failed attempt tracking and account locking
     * 6. Resets failed attempts on successful login
     * 7. Detects first login scenarios
     * 8. Generates JWT tokens with user permissions and tenant context
     * 
     * @param loginRequest Contains username and password
     * @return LoginResponse with tokens, user info, and first login flag
     * @throws InvalidCredentialsException if credentials are invalid or tenant context missing
     * @throws AccountLockedException      if account is locked
     */
    @Transactional(noRollbackFor = { InvalidCredentialsException.class, AccountLockedException.class, TemporaryPasswordSentException.class })
    public AuthResponseDTOs.LoginResponse authenticate(LoginRequestDTO loginRequest) {
        log.debug("Authenticating user: {}", loginRequest.getUsername());

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            log.error("Authentication attempted without tenant context for user: {}", loginRequest.getUsername());
            throw new InvalidCredentialsException("Could not resolve tenant. Check subdomain or header.");
        }

        log.debug("Authenticating user: {} in tenant: {}", loginRequest.getUsername(), tenantId);

        UserEntity user = userRepository.findByUsernameOrEmailAndTenantId(loginRequest.getUsername(), tenantId)
                .orElseThrow(() -> {
                    log.warn("Authentication failed: User not found in tenant - user: {}, tenant: {}", 
                            loginRequest.getUsername(), tenantId);
                    return new InvalidCredentialsException("Invalid username or password");
                });

        if (!user.getIsActive()) {
            log.warn("Authentication failed: User inactive - user: {}, tenant: {}", 
                    loginRequest.getUsername(), tenantId);
            throw new InvalidCredentialsException("User account is disabled");
        }

        if (isAccountLocked(user)) {
            log.warn("Authentication failed: Account locked - user: {}, tenant: {}", 
                    loginRequest.getUsername(), tenantId);
            throw new AccountLockedException("Account is temporarily locked due to failed login attempts");
        }

        if (user.getIsFirstLogin() && user.getTemporaryPassword() != null) {
            return handleTemporaryPasswordLogin(user, loginRequest, tenantId);
        }

        if (user.getIsFirstLogin() && (user.getPassword() == null || user.getPassword().trim().isEmpty())) {
            return handleFirstLoginWithoutPassword(user, loginRequest, tenantId);
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            handleFailedLoginAttempt(user);
            log.warn("Authentication failed: Invalid password - user: {}, tenant: {}", 
                    loginRequest.getUsername(), tenantId);
            throw new InvalidCredentialsException("Invalid username or password");
        }
        
        resetFailedLoginAttempts(user);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        List<String> permissions = getUserPermissions(user);
        List<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        CustomUserPrincipal userPrincipal = CustomUserPrincipal.create(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userPrincipal, null, authorities);

        String accessToken = jwtUtil.generateAccessToken(authentication, tenantId, user.getId(),
                user.getIsFirstLogin(), user.getRoles());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), tenantId, user.getId(), user.getRoles());

        boolean isFirstLogin = user.getIsFirstLogin();

        log.info("Authentication successful for user: {} in tenant: {}", loginRequest.getUsername(), tenantId);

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
     * Handles first login for users without a password set.
     * 
     * Generates a temporary password, saves it, and sends it to the user's email.
     * Throws an exception to prompt the user to check their email.
     * 
     * @param user User entity that is logging in
     * @param loginRequest Login request containing username
     * @param tenantId Current tenant ID
     * @return LoginResponse with temporary password details
     * @throws TemporaryPasswordSentException if a temporary password is sent
     */
    private AuthResponseDTOs.LoginResponse handleFirstLoginWithoutPassword(UserEntity user,
            LoginRequestDTO loginRequest, UUID tenantId) {
        log.info("First login detected for user without password: {} in tenant: {}", user.getUsername(), tenantId);

        String temporaryPassword = generateTemporaryPassword();

        user.setTemporaryPassword(passwordEncoder.encode(temporaryPassword));
        user.setTemporaryPasswordExpiry(LocalDateTime.now().plusHours(24));
        user.setTemporaryPasswordSent(true);
        userRepository.save(user);

        emailService.sendTemporaryPasswordEmail(user.getEmail(), user.getUsername(), temporaryPassword);

        log.info("Temporary password sent to user: {} in tenant: {}", user.getUsername(), tenantId);

        throw new TemporaryPasswordSentException(
                "A temporary password has been sent to your email. Please check your email and try again.");
    }

    /**
     * Handles login using a temporary password.
     * 
     * Validates the temporary password and its expiration, then resets it
     * to the user's main password after successful authentication.
     * 
     * @param user User entity that is logging in
     * @param loginRequest Login request containing username and temporary password
     * @param tenantId Current tenant ID
     * @return LoginResponse with new access and refresh tokens
     * @throws InvalidCredentialsException if temporary password is invalid or expired
     */
    private AuthResponseDTOs.LoginResponse handleTemporaryPasswordLogin(UserEntity user, LoginRequestDTO loginRequest, UUID tenantId) {
        log.info("Temporary password login attempt for user: {} in tenant: {}", user.getUsername(), tenantId);

        if (user.getTemporaryPasswordExpiry() != null
                && LocalDateTime.now().isAfter(user.getTemporaryPasswordExpiry())) {
            log.warn("Temporary password expired for user: {} in tenant: {}", user.getUsername(), tenantId);
            throw new InvalidCredentialsException("Temporary password has expired. Please request a new one.");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getTemporaryPassword())) {
            handleFailedLoginAttempt(user);
            log.warn("Authentication failed: Invalid temporary password - user: {}, tenant: {}", 
                    loginRequest.getUsername(), tenantId);
            throw new InvalidCredentialsException("Invalid temporary password");
        }

        resetFailedLoginAttempts(user);
        user.setLastLogin(LocalDateTime.now());

        user.setPassword(user.getTemporaryPassword());
        user.setTemporaryPassword(null);
        user.setTemporaryPasswordExpiry(null);
        user.setTemporaryPasswordSent(false);

        userRepository.save(user);

        List<String> permissions = getUserPermissions(user);
        List<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        CustomUserPrincipal userPrincipal = CustomUserPrincipal.create(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userPrincipal, null, authorities);

        String accessToken = jwtUtil.generateAccessToken(authentication, tenantId, user.getId(), true, user.getRoles());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), tenantId, user.getId(), user.getRoles());

        log.info("Temporary password authentication successful for user: {} in tenant: {}", 
                user.getUsername(), tenantId);

        return AuthResponseDTOs.LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(calculateTokenExpiration(accessToken))
                .username(user.getUsername())
                .permissions(permissions)
                .isFirstLogin(true)
                .isPasswordChangeRequired(true)
                .build();
    }

    /**
     * Generates a secure temporary password for first-time users.
     * 
     * The password meets complexity requirements:
     * - At least 12 characters long
     * - Contains uppercase, lowercase, digits, and special characters
     * 
     * @return Generated temporary password
     */
    private String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@$!%*?&";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        password.append(chars.charAt(random.nextInt(26)));
        password.append(chars.charAt(26 + random.nextInt(26)));
        password.append(chars.charAt(52 + random.nextInt(10)));
        password.append(chars.charAt(62 + random.nextInt(7)));

        for (int i = 4; i < 12; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        List<Character> charList = password.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toList());
        Collections.shuffle(charList, random);

        return charList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining());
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

        Optional<UserEntity> userOpt = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                .filter(UserEntity::getIsActive);

        if (userOpt.isEmpty()) {
            log.warn("Token refresh failed: User not found or inactive - user: {}, tenant: {}", username, tenantId);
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

        String newAccessToken = jwtUtil.generateAccessToken(authentication, tenantId, userId, user.getIsFirstLogin(), user.getRoles());

        log.debug("Token refreshed successfully for user: {} in tenant: {}", username, tenantId);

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
     * @throws InvalidCredentialsException if current password is incorrect or tenant context missing
     * @throws PasswordValidationException if new password doesn't meet requirements
     */
    public void changePassword(String username, ChangePasswordRequestDTO changePasswordRequest) {
        log.debug("Password change requested for user: {}", username);

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            log.error("Password change attempted without tenant context for user: {}", username);
            throw new InvalidCredentialsException("Tenant context not available");
        }

        UserEntity user = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                .filter(UserEntity::getIsActive)
                .orElseThrow(() -> {
                    log.warn("Password change failed: User not found or inactive - user: {}, tenant: {}", username, tenantId);
                    return new InvalidCredentialsException("User not found");
                });

        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            log.warn("Password change failed: Incorrect current password - user: {}, tenant: {}", username, tenantId);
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

        log.info("Password changed successfully for user: {} in tenant: {}", username, tenantId);
    }

    /**
     * Initiates password reset process by generating reset token and sending email.
     * 
     * @param usernameOrEmail Username or email to reset password for
     */
    public void initiatePasswordReset(String usernameOrEmail) {
        log.debug("Password reset initiated for: {}", usernameOrEmail);

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            log.error("Password reset attempted without tenant context for: {}", usernameOrEmail);
            return;
        }

        Optional<UserEntity> userOpt = userRepository.findByUsernameOrEmailAndTenantId(usernameOrEmail, tenantId);

        if (userOpt.isEmpty()) {
            log.warn("Password reset requested for non-existent user in tenant: user={}, tenant={}", 
                    usernameOrEmail, tenantId);
            return;
        }

        UserEntity user = userOpt.get();

        String resetToken = jwtUtil.generatePasswordResetToken(user.getUsername(), user.getTenantId(), user.getId(), user.getRoles());
        LocalDateTime resetTokenExpiry = LocalDateTime.now().plusHours(passwordResetTokenValidityHours);

        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiry(resetTokenExpiry);
        userRepository.save(user);

        emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), resetToken);

        log.info("Password reset email sent for user: {} in tenant: {}", user.getUsername(), tenantId);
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
     * @throws InvalidCredentialsException if user not found or tenant context missing
     */
    public void unlockAccount(String username) {
        log.debug("Unlocking account for user: {}", username);

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            log.error("Account unlock attempted without tenant context for user: {}", username);
            throw new InvalidCredentialsException("Tenant context not available");
        }

        UserEntity user = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                .filter(UserEntity::getIsActive)
                .orElseThrow(() -> {
                    log.warn("Account unlock failed: User not found or inactive - user: {}, tenant: {}", username, tenantId);
                    return new InvalidCredentialsException("User not found");
                });

        resetFailedLoginAttempts(user);

        log.info("Account unlocked successfully for user: {} in tenant: {}", username, tenantId);
    }

    /**
     * Gets current user information including permissions.
     * 
     * @param username Current user's username
     * @return User information response
     * @throws InvalidCredentialsException if user not found or tenant context missing
     */
    public AuthResponseDTOs.UserInfoResponse getCurrentUserInfo(String username) {
        log.debug("Getting user info for: {}", username);

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            log.error("User info requested without tenant context for user: {}", username);
            throw new InvalidCredentialsException("Tenant context not available");
        }

        UserEntity user = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                .filter(UserEntity::getIsActive)
                .orElseThrow(() -> {
                    log.warn("User info failed: User not found or inactive - user: {}, tenant: {}", username, tenantId);
                    return new InvalidCredentialsException("User not found");
                });

        List<String> permissions = getUserPermissions(user);

        return AuthResponseDTOs.UserInfoResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .isFirstLogin(user.getIsFirstLogin())
                .lastLogin(user.getLastLogin())
                .permissions(permissions)
                .tenantId(tenantId.toString())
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

        // Add logic to invalidate tokens in a blacklist
        // For now, just log the event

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

        log.warn("Failed login attempt #{} for user: {} in tenant: {}", 
                user.getFailedAttempts(), user.getUsername(), user.getTenantId());

        if (user.getFailedAttempts() >= maxFailedAttempts) {
            log.warn("Account locked for user: {} in tenant: {} due to {} failed attempts",
                    user.getUsername(), user.getTenantId(), maxFailedAttempts);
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
            log.debug("Reset failed login attempts for user: {} in tenant: {}", 
                    user.getUsername(), user.getTenantId());
        }
    }

    /**
     * Extracts user permissions from roles and returns as string list.
     * 
     * @param user User entity to get permissions for
     * @return List of permission names
     */
    public List<String> getUserPermissions(UserEntity user) {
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