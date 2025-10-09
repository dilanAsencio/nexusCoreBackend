package com.nexuscore.auth.service;

import com.nexuscore.academic.model.PersonEntity;
import com.nexuscore.academic.repository.PersonRepository;
import com.nexuscore.auth.command.VerificationEmailCommand;
import com.nexuscore.auth.dto.PublicAuthResponseDTOs;
import com.nexuscore.auth.exception.InvalidTokenException;
import com.nexuscore.auth.exception.InvalidUserException;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EmailVerificationService {

    private final PublicAuthenticationService publicAuthenticationService;
    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final EmailService emailService;
    private final RedisTemplate<String, String> redisTemplate;
    private final StatusRepository statusRepository;

    @Value("${app.verification.email.expiry-minutes:30}")
    private Integer emailVerificationTokenExpiryVariable;

    private static final String REDIS_PREFIX_EMAIL_VERIFICATION = "email_verification:";

    @Transactional
    public PublicAuthResponseDTOs.VerifyEmailResponse verifyEmail(String emailVerificationToken) {
        log.debug("Verifying email verification token: {}", emailVerificationToken);

        try {
            UUID tenantId = TenantContext.getTenantId();

            UserEntity user = userRepository.findByEmailVerificationToken(emailVerificationToken)
                    .orElseThrow(() -> new InvalidTokenException("Token de verificación inválido o expirado"));

            if (!user.getTenantId().equals(tenantId)) {
                throw new InvalidTokenException("Token de verificación no válido para este tenant");
            }

            if (user.getIsActive() && user.getStatus().getCode().equals(StatusConstants.ACTIVE)) {
                return PublicAuthResponseDTOs.VerifyEmailResponse.builder()
                        .success(true)
                        .message("La cuenta ya está activada. Puedes iniciar sesión.")
                        .timestamp(Instant.now())
                        .build();
            }

            if (user.getEmailVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
                throw new InvalidTokenException("El token de verificación ha expirado. Solicita un nuevo token.");
            }

            activateUserAccount(user);

            updatePersonStatus(user);

            cleanupVerificationToken(emailVerificationToken);

            sendWelcomeEmailAsync(user);

            log.info("Email verified successfully for user: {} in tenant: {}", user.getUsername(), tenantId);

            return PublicAuthResponseDTOs.VerifyEmailResponse.builder()
                    .success(true)
                    .message("¡Cuenta verificada exitosamente! Ya puedes iniciar sesión.")
                    .timestamp(Instant.now())
                    .build();

        } catch (InvalidTokenException e) {
            log.warn("Invalid email verification token: {} - Error: {}", emailVerificationToken, e.getMessage());
            return PublicAuthResponseDTOs.VerifyEmailResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .timestamp(Instant.now())
                    .build();
        } catch (Exception e) {
            log.error("Verification failed for token: {} - Error: {}", emailVerificationToken, e.getMessage(), e);
            return PublicAuthResponseDTOs.VerifyEmailResponse.builder()
                    .success(false)
                    .message("Error interno durante la verificación. Por favor intenta nuevamente.")
                    .timestamp(Instant.now())
                    .build();
        }
    }

    /**
     * Resend verification email for unverified users
     */
    @Transactional
    public PublicAuthResponseDTOs.GenericResponse resendVerificationEmail(String email) {
        try {
            UUID tenantId = TenantContext.getTenantId();

            //TODO: this errors are not working
            UserEntity user = userRepository.findByTenantIdAndEmail(tenantId, email)
                    .orElseThrow(() -> new InvalidUserException("Usuario no encontrado"));

            if (user.getEmailVerified() != null && user.getEmailVerified()) {
                throw new InvalidUserException("El correo ya está verificado");
            }

            validateResendRateLimit(email);

            String newToken = UUID.randomUUID().toString();
            user.setEmailVerificationToken(newToken);
            user.setEmailVerificationTokenExpiry(LocalDateTime.now().plusMinutes(emailVerificationTokenExpiryVariable));
            userRepository.save(user);

            publicAuthenticationService.cacheVerificationToken(newToken, user.getId());

            VerificationEmailCommand verificationEmailCommand = VerificationEmailCommand.builder()
                    .email(email)
                    .verificationToken(newToken)
                    .verificationExpiryMinutes(emailVerificationTokenExpiryVariable)
                    .firstName(user.getFirstName())
                    .build();

            CompletableFuture.runAsync(() -> emailService.sendVerificationEmail(verificationEmailCommand));

            return PublicAuthResponseDTOs.GenericResponse.success(
                    "Correo de verificación reenviado exitosamente."
            );

        } catch (Exception e) {
            log.error("Failed to resend verification email for: {}", email, e);
            return PublicAuthResponseDTOs.GenericResponse.failure(e.getMessage());
        }
    }

    /**
     * Activate a user account
     */
    private void activateUserAccount(UserEntity user) {
        StatusEntity status = statusRepository.findByCode(StatusConstants.ACTIVE).orElseThrow(() -> new InvalidUserException(StatusConstants.ACTIVE));
        user.setEmailVerified(true);
        user.setIsActive(true);
        user.setStatus(status);
        user.setUpdatedBy(user.getId());
        user.setUpdatedAt(LocalDateTime.now());
        user.setEmailVerificationTokenExpiry(null);
        userRepository.save(user);
    }

    /**
     * Update person status
     */
    private void updatePersonStatus(UserEntity user) {
        StatusEntity status = statusRepository.findByCode(StatusConstants.ACTIVE).orElseThrow(() -> new InvalidUserException(StatusConstants.ACTIVE));
        PersonEntity person = personRepository.findByUserId(user);
        if (person != null) {
            person.setIsActive(true);
            person.setStatus(status);
            person.setUpdatedBy(user.getId());
            person.setUpdatedAt(LocalDateTime.now());
            personRepository.save(person);
        }
    }

    /**
     * Clean up verification token from Redis
     */
    private void cleanupVerificationToken(String token) {
        String redisKey = REDIS_PREFIX_EMAIL_VERIFICATION + token;
        redisTemplate.delete(redisKey);
    }

    /**
     * Send welcome email asynchronously
     */
    private void sendWelcomeEmailAsync(UserEntity user) {
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendWelcomeEmail(user.getEmail(), user.getUsername(), false);
                log.info("Welcome email sent to: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send welcome email to: {}", user.getEmail(), e);
            }
        });
    }

    /**
     * Validate resend email rate limiting
     */
    private void validateResendRateLimit(String email) {
        String redisKey = "resend_attempts:" + email;
        String attempts = redisTemplate.opsForValue().get(redisKey);

        if (attempts != null && Integer.parseInt(attempts) >= 3) {
            throw new InvalidUserException("Demasiados intentos de reenvío. Espera antes de intentar nuevamente.");
        }

        redisTemplate.opsForValue().increment(redisKey);
        redisTemplate.expire(redisKey, 1, TimeUnit.HOURS);
    }

}
