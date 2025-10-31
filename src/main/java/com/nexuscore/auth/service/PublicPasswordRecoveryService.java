package com.nexuscore.auth.service;

import com.nexuscore.auth.dto.PublicAuthRequestDTOs;
import com.nexuscore.auth.dto.PublicAuthResponseDTOs;
import com.nexuscore.auth.exception.InvalidTokenException;
import com.nexuscore.auth.exception.InvalidUserException;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PublicPasswordRecoveryService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtUtil jwtUtil;
    private static final String REDIS_PASSWORD_RESET = "pwd_reset:";
    private static final int MAX_PASSWORD_RESET_ATTEMPTS = 3;
    private final StatusRepository statusRepository;

    @Transactional
    public PublicAuthResponseDTOs.PasswordRecoveryResponse forgotPassword(PublicAuthRequestDTOs.ForgotPasswordRequest request) {
        try {
            UUID tenantId = TenantContext.getTenantId();

            validatePasswordResetRateLimit(request.getEmail());

            userRepository.findByTenantIdAndEmail(tenantId, request.getEmail())
                    .ifPresent(user -> {
                        if (Boolean.TRUE.equals(user.getEmailVerified())) {
                            generateAndSendPasswordResetToken(user);
                        }
                    });

            trackPasswordResetAttempt(request.getEmail());

            return PublicAuthResponseDTOs.PasswordRecoveryResponse.success();

        } catch (Exception e) {
            log.error("Forgot password error for email: {}", request.getEmail(), e);
            return PublicAuthResponseDTOs.PasswordRecoveryResponse.failure("Error interno del servidor");
        }
    }

    @Transactional
    public PublicAuthResponseDTOs.GenericResponse resetPassword(PublicAuthRequestDTOs.ResetPasswordRequest request) {
        try {
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                throw new InvalidUserException("Las contraseñas no coinciden");
            }

            UserEntity user = userRepository.findByPasswordResetToken(request.getResetToken())
                    .orElseThrow(() -> new InvalidTokenException("Token de recuperación inválido o expirado"));

            if (user.getPasswordResetTokenExpiry().isBefore(LocalDateTime.now())) {
                throw new InvalidTokenException("El token ha expirado. Solicita un nuevo token de recuperación.");
            }

            StatusEntity status = statusRepository.findByCode(StatusConstants.ACTIVE).orElseThrow(() -> new InvalidUserException(StatusConstants.ACTIVE));

            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            user.setPasswordResetToken(null);
            user.setPasswordResetTokenExpiry(null);
            user.setPasswordChangedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            user.setUpdatedBy(user.getId());
            user.setIsFirstLogin(false);
            user.setIsActive(true);
            user.setEmailVerified(true);
            user.setStatus(status);
            userRepository.save(user);

            sendPasswordChangedEmailAsync(user);

            log.info("Password reset successful for user: {}", user.getUsername());

            return PublicAuthResponseDTOs.GenericResponse.success(
                    "Contraseña restablecida exitosamente. Ya puedes iniciar sesión con tu nueva contraseña."
            );

        } catch (InvalidTokenException | InvalidUserException e) {
            throw e;
        } catch (Exception e) {
            log.error("Password reset error", e);
            throw new InvalidUserException("Error interno durante el restablecimiento de contraseña");
        }
    }

    @Transactional
    public PublicAuthResponseDTOs.GenericResponse changePassword(PublicAuthRequestDTOs.ChangePasswordRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String token = (String) authentication.getCredentials();
            String username = jwtUtil.getUsernameFromToken(token);
            UUID tenantId = TenantContext.getTenantId();

            UserEntity user = userRepository.findByTenantIdAndUsername(tenantId, username)
                    .orElseThrow(() -> new InvalidUserException("Usuario no encontrado"));

            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new InvalidUserException("Contraseña actual incorrecta");
            }

            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                throw new InvalidUserException("Las contraseñas nuevas no coinciden");
            }

            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            user.setPasswordChangedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            sendPasswordChangedEmailAsync(user);

            log.info("Password changed for user: {}", user.getUsername());

            return PublicAuthResponseDTOs.GenericResponse.success("Contraseña cambiada exitosamente.");

        } catch (InvalidUserException e) {
            throw e;
        } catch (Exception e) {
            log.error("Change password error", e);
            throw new InvalidUserException("Error interno al cambiar la contraseña");
        }
    }

    private void validatePasswordResetRateLimit(String email) {
        String key = REDIS_PASSWORD_RESET + email;
        String attempts = redisTemplate.opsForValue().get(key);
        if (attempts != null && Integer.parseInt(attempts) >= MAX_PASSWORD_RESET_ATTEMPTS) {
            throw new InvalidUserException("Demasiados intentos de recuperación. Espera una hora.");
        }
    }

    private void generateAndSendPasswordResetToken(UserEntity user) {
        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        userRepository.save(user);

        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), resetToken);
                log.info("Password reset email sent to: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send password reset email to: {}", user.getEmail(), e);
            }
        });
    }

    private void trackPasswordResetAttempt(String email) {
        String key = REDIS_PASSWORD_RESET + email;
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 1, TimeUnit.HOURS);
    }

    private void sendPasswordChangedEmailAsync(UserEntity user) {
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPasswordChangedEmail(user.getEmail(), user.getFirstName(), user.getPasswordChangedAt());
                log.info("Password changed confirmation email sent to: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send password changed email to: {}", user.getEmail(), e);
            }
        });
    };
}
