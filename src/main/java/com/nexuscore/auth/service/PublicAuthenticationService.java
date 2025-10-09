package com.nexuscore.auth.service;

import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.PersonEntity;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.academic.repository.PersonRepository;
import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.admission.repository.PreRegistrationRepository;
import com.nexuscore.auth.command.VerificationEmailCommand;
import com.nexuscore.auth.dto.PublicAuthRequestDTOs;
import com.nexuscore.auth.dto.PublicAuthResponseDTOs;
import com.nexuscore.auth.dto.PublicUserRegisterRequestDto;
import com.nexuscore.auth.exception.InvalidTokenException;
import com.nexuscore.auth.exception.InvalidUserException;
import com.nexuscore.auth.model.PermissionEntity;
import com.nexuscore.auth.model.RoleEntity;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.RoleRepository;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.security.CustomUserPrincipal;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.RolesConstants;
import com.nexuscore.common.util.constants.StatusConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Enhanced PublicAuthService with validation, rate limiting and improved error handling.
 *
 * @author Stephano Hernandez
 * @version 2.0
 * @since 2025-09-24
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PublicAuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PersonRepository personRepository;
    private final PreRegistrationRepository preRegistrationRepository;
    private final CampusRepository campusRepository;
    private final StatusRepository statusRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtUtil jwtUtil;
    private final AuthService authService;

    @Value("${app.verification.email.expiry-minutes:30}")
    private Integer emailVerificationTokenExpiryVariable;

    @Value("${app.jwt.expiration:3600}")
    private Long jwtExpiration;

    @Value("${nexuscore.auth.max-failed-attempts:3}")
    private int maxFailedAttempts;

    private static final String REDIS_PREFIX_REGISTRATION_ATTEMPTS = "registration_attempts:";
    private static final String REDIS_PREFIX_EMAIL_VERIFICATION = "email_verification:";
    private static final String REDIS_LOGIN_ATTEMPTS = "login_attempts:";
    private static final String REDIS_REFRESH_TOKEN = "refresh_token:";
    private static final int MAX_REGISTRATION_ATTEMPTS_PER_HOUR = 5;
    private static final String PARENT_PERSON_TYPE_ID = "fa1e0b84-7c7d-4c86-800a-aca24d9aa65d";

    @Transactional
    public PublicAuthResponseDTOs.RegisterResponse publicRegister(PublicUserRegisterRequestDto registerRequest) {
        log.debug("Starting registration for user: {}", registerRequest.getUsername());

        try {
            UUID tenantId = TenantContext.getTenantId();

            validateRegistrationRateLimit(registerRequest.getEmail());

            validateUserUniqueness(tenantId, registerRequest);

            UserEntity user = createEnhancedUserEntity(tenantId, registerRequest);
            userRepository.save(user);

            PersonEntity person = createPersonEntity(tenantId, registerRequest, user);
            personRepository.save(person);

            StatusEntity status = statusRepository.findByCode(StatusConstants.PENDING).orElseThrow(() -> new InvalidUserException(StatusConstants.PENDING));
            Campus campus = campusRepository.findByIdAndTenantId(registerRequest.getCampusId(), tenantId).orElseThrow(() -> new ResourceNotFoundException("Campus not found with ID: " + registerRequest.getCampusId(), ErrorCode.CAMPUS_002));
            PreRegistration preRegistration = PreRegistration.builder()
                    .tenantId(tenantId)
                    .campus(campus)
                    .createdBy(user.getId())
                    .parent(person)
                    .status(status)
                    .studentInfo(new HashMap<>())
                    .customFields(new HashMap<>())
                    .submittedAt(OffsetDateTime.now())
                    .build();
            preRegistrationRepository.save(preRegistration);

            cacheVerificationToken(user.getEmailVerificationToken(), user.getId());

            sendPendingApprovalEmailAsync(registerRequest.getUsername(), registerRequest.getEmail());

            trackRegistrationAttempt(registerRequest.getEmail());

            log.info("User registered successfully: {} in tenant: {}", user.getUsername(), tenantId);

            return PublicAuthResponseDTOs.RegisterResponse.builder()
                    .success(true)
                    .message("Registro exitoso. Por favor verifica tu correo electrónico para activar tu cuenta.")
                    .requiresEmailVerification(true)
                    .verificationExpiryMinutes(emailVerificationTokenExpiryVariable)
                    .timestamp(Instant.now())
                    .build();

        } catch (InvalidUserException e) {
            log.warn("Registration failed for user {}: {}", registerRequest.getUsername(), e.getMessage());
            return PublicAuthResponseDTOs.RegisterResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .timestamp(Instant.now())
                    .build();
        } catch (Exception e) {
            log.error("Unexpected error during registration for user: {}", registerRequest.getUsername(), e);
            return PublicAuthResponseDTOs.RegisterResponse.builder()
                    .success(false)
                    .message("Error interno durante el registro. Por favor intenta nuevamente.")
                    .timestamp(Instant.now())
                    .build();
        }
    }

    @Transactional
    public PublicAuthResponseDTOs.LoginResponse login(PublicAuthRequestDTOs.LoginRequest loginRequest) {
        log.debug("Login attempt for user: {}", loginRequest.getUsername());

        try {
            UUID tenantId = TenantContext.getTenantId();

            validateLoginRateLimit(loginRequest.getUsername());

            UserEntity user = userRepository.findByTenantIdAndUsername(tenantId, loginRequest.getUsername())
                    .orElseThrow(() -> new InvalidUserException("Credenciales inválidas"));

            if (user.getStatus().getCode().equals(StatusConstants.BLOCKED)) {
                throw new InvalidUserException("Cuenta bloqueada. Contacta al administrador.");
            }

            if (!user.getEmailVerified()) {
                throw new InvalidUserException("Debes verificar tu correo electrónico antes de iniciar sesión.");
            }

            jwtToken token = getJwtToken(user, tenantId);

            updateUserLoginInfo(user);

            cacheRefreshToken(token.refreshToken(), user.getId());

            resetLoginAttempts(loginRequest.getUsername());

            log.info("Successful login for user: {} in tenant: {}", user.getUsername(), tenantId);

            return PublicAuthResponseDTOs.LoginResponse.builder()
                    .success(true)
                    .message("Login exitoso")
                    .accessToken(token.accessToken())
                    .refreshToken(token.refreshToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration)
                    .user(buildUserInfo(user))
                    .timestamp(Instant.now())
                    .build();

        } catch (InvalidUserException e) {
            trackLoginAttempt(loginRequest.getUsername());
            throw e;
        } catch (Exception e) {
            log.error("Login error for user: {}", loginRequest.getUsername(), e);
            trackLoginAttempt(loginRequest.getUsername());
            throw new InvalidUserException("Error durante el inicio de sesión");
        }
    }

    @Transactional
    public PublicAuthResponseDTOs.LoginResponse refreshToken(PublicAuthRequestDTOs.RefreshTokenRequest request) {
        try {
            UUID userId = jwtUtil.getUserIdFromToken(request.getRefreshToken());
            UUID tenantId = TenantContext.getTenantId();

            String cachedToken = redisTemplate.opsForValue().get(REDIS_REFRESH_TOKEN + userId);
            if (cachedToken == null || !cachedToken.equals(request.getRefreshToken())) {
                throw new InvalidTokenException("Refresh token inválido o expirado");
            }

            UserEntity user = userRepository.findById(userId)
                    .orElseThrow(() -> new InvalidUserException("Usuario no encontrado"));

            jwtToken token = getJwtToken(user, tenantId);

            cacheRefreshToken(token.refreshToken, userId);

            return PublicAuthResponseDTOs.LoginResponse.builder()
                    .success(true)
                    .message("Token renovado exitosamente")
                    .accessToken(token.accessToken)
                    .refreshToken(token.refreshToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration)
                    .user(buildUserInfo(user))
                    .timestamp(Instant.now())
                    .build();

        } catch (Exception e) {
            log.error("Token refresh error", e);
            throw new InvalidTokenException("Error al renovar el token");
        }
    }

    private record jwtToken(String accessToken, String refreshToken) {
    }

    private void validateLoginRateLimit(String username) {
        String key = REDIS_LOGIN_ATTEMPTS + username;
        String attempts = redisTemplate.opsForValue().get(key);
        if (attempts != null && Integer.parseInt(attempts) >= maxFailedAttempts) {
            throw new InvalidUserException("Demasiados intentos de inicio de sesión. Espera una hora.");
        }
    }

    private void trackLoginAttempt(String username) {
        String key = REDIS_LOGIN_ATTEMPTS + username;
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 1, TimeUnit.HOURS);
    }

    private void resetLoginAttempts(String username) {
        String key = REDIS_LOGIN_ATTEMPTS + username;
        redisTemplate.delete(key);
    }

    private void updateUserLoginInfo(UserEntity user) {
        user.setLastLogin(LocalDateTime.now());
        user.setFailedAttempts(0);
        userRepository.save(user);
    }

    private void cacheRefreshToken(String refreshToken, UUID userId) {
        String key = REDIS_REFRESH_TOKEN + userId;
        redisTemplate.opsForValue().set(key, refreshToken, jwtExpiration, TimeUnit.SECONDS);
    }

    private PublicAuthResponseDTOs.LoginResponse.UserInfo buildUserInfo(UserEntity user) {
        List<String> roles = user.getRoles()
                .stream()
                .map(RoleEntity::getName)
                .toList();

        List<String> permissions = user.getRoles()
                .stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionEntity::getName)
                .distinct()
                .toList();

        return PublicAuthResponseDTOs.LoginResponse.UserInfo.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .roles(roles)
                .permissions(permissions)
                .emailVerified(user.getEmailVerified())
                .build();
    }

    /**
     * Validate registration rate limiting
     */
    private void validateRegistrationRateLimit(String email) {
        String redisKey = REDIS_PREFIX_REGISTRATION_ATTEMPTS + email;
        String attempts = redisTemplate.opsForValue().get(redisKey);

        if (attempts != null && Integer.parseInt(attempts) >= MAX_REGISTRATION_ATTEMPTS_PER_HOUR) {
            throw new InvalidUserException("Demasiados intentos de registro. Espera una hora antes de intentar nuevamente.");
        }
    }

    /**
     * Enhanced user uniqueness validation
     */
    private void validateUserUniqueness(UUID tenantId, PublicUserRegisterRequestDto registerRequest) {
        if (userRepository.existsByTenantIdAndEmail(tenantId, registerRequest.getEmail())) {
            throw new InvalidUserException("Ya existe una cuenta con este correo electrónico");
        }

        if (userRepository.existsByTenantIdAndUsername(tenantId, registerRequest.getUsername())) {
            throw new InvalidUserException("Este nombre de usuario ya está en uso");
        }
    }

    /**
     * Create enhanced user entity
     */
    private UserEntity createEnhancedUserEntity(UUID tenantId, PublicUserRegisterRequestDto registerRequest) {
        String emailVerificationToken = UUID.randomUUID().toString();

        RoleEntity role = roleRepository.findByName(RolesConstants.PARENT);
        StatusEntity status = statusRepository.findByCode(StatusConstants.PENDING).orElseThrow(() -> new InvalidUserException(StatusConstants.PENDING));

        return UserEntity.builder()
                .tenantId(tenantId)
                .email(registerRequest.getEmail())
                .username(registerRequest.getUsername())
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .password(passwordEncoder.encode(" "))
                .temporaryPasswordSent(false)
                .emailVerificationToken(emailVerificationToken)
                .emailVerificationTokenExpiry(LocalDateTime.now().plusMinutes(emailVerificationTokenExpiryVariable))
                .emailVerified(false)
                .isActive(false)
                .failedAttempts(0)
                .status(status)
                .createdAt(LocalDateTime.now())
                .roles(Set.of(role))
                .build();
    }

    /**
     * Create person entity
     */
    private PersonEntity createPersonEntity(UUID tenantId, PublicUserRegisterRequestDto registerRequest, UserEntity user) {

        StatusEntity status = statusRepository.findByCode(StatusConstants.PENDING).orElseThrow(() -> new InvalidUserException(StatusConstants.PENDING));

        return PersonEntity.builder()
                .tenantId(tenantId)
                .personTypeId(UUID.fromString(PARENT_PERSON_TYPE_ID))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .fullName(user.getFullName())
                .documentType(registerRequest.getDocumentType())
                .documentNumber(registerRequest.getDocumentNumber())
                .email(registerRequest.getEmail())
                .phone(registerRequest.getPhone())
                .mobilePhone(registerRequest.getMobilePhone())
                .dateOfBirth(registerRequest.getDateOfBirth())
                .gender(registerRequest.getGender())
                .isActive(false)
                .status(status)
                .userId(user)
                .createdBy(user.getId())
                .createdAt(LocalDateTime.now())
                .build();
    }

    /**
     * Cache verification token in Redis
     */
    public void cacheVerificationToken(String token, UUID userId) {
        String redisKey = REDIS_PREFIX_EMAIL_VERIFICATION + token;
        redisTemplate.opsForValue().set(redisKey, userId.toString(), emailVerificationTokenExpiryVariable, TimeUnit.MINUTES);
    }

    /**
     * Send verification email asynchronously
     */
    private void sendVerificationEmailAsync(PublicUserRegisterRequestDto registerRequest, String token) {
        VerificationEmailCommand verificationEmailCommand = VerificationEmailCommand.builder()
                .email(registerRequest.getEmail())
                .verificationToken(token)
                .verificationExpiryMinutes(emailVerificationTokenExpiryVariable)
                .firstName(registerRequest.getFirstName())
                .build();

        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendVerificationEmail(verificationEmailCommand);
                log.info("Verification email sent to: {}", registerRequest.getEmail());
            } catch (Exception e) {
                log.error("Failed to send verification email to: {}", registerRequest.getEmail(), e);
            }
        });
    }

    /**
     * Send pending approval email asynchronously
     */
    private void sendPendingApprovalEmailAsync(String userFirstName, String userEmail) {
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPendingApprovalEmail(userFirstName, userEmail);
            } catch (Exception e) {
                log.error("Failed to send verification email {} ", e);
            }
        });
    }

    /**
     * Track registration attempt
     */
    private void trackRegistrationAttempt(String email) {
        String redisKey = REDIS_PREFIX_REGISTRATION_ATTEMPTS + email;
        redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 1, TimeUnit.HOURS);
        redisTemplate.opsForValue().increment(redisKey);
    }

    private jwtToken getJwtToken(UserEntity user, UUID tenantId) {
        List<String> permissions = authService.getUserPermissions(user);
        List<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        CustomUserPrincipal userPrincipal = CustomUserPrincipal.create(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userPrincipal, null, authorities);

        String accessToken = jwtUtil.generateAccessToken(authentication, tenantId, user.getId(),
                user.getIsFirstLogin(), user.getRoles());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), tenantId, user.getId(), user.getRoles());
        jwtToken result = new jwtToken(accessToken, refreshToken);
        return result;
    }
}