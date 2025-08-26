package com.nexuscore.auth.service;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.security.CustomUserPrincipal;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Custom User Details Service for NexusCore Academic platform
 * 
 * This service implements Spring Security's UserDetailsService interface
 * and provides user authentication information with multi-tenant support.
 * It loads user details from the database and creates appropriate
 * UserDetails objects for Spring Security authentication.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads user details by username using current tenant context
     * 
     * This method is called by Spring Security during authentication.
     * It uses the current tenant context to load the user from the
     * appropriate tenant scope.
     * 
     * @param username Username to load user details for
     * @return UserDetails Spring Security user details object
     * @throws UsernameNotFoundException if user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UUID tenantId = TenantContext.getTenantId();
        
        if (tenantId == null) {
            log.error("Attempted to load user {} without tenant context", username);
            throw new UsernameNotFoundException("No se pudo resolver el tenant desde la request. Verifica el subdominio o encabezado.");
        }
        
        return loadUserByUsernameAndTenantId(username, tenantId);
    }

    /**
     * Loads user details by username and tenant ID
     * 
     * This method provides explicit tenant-aware user loading, which is
     * useful for JWT authentication where tenant information comes from
     * the token rather than the current context.
     * 
     * @param username Username to load user details for
     * @param tenantId Tenant ID to scope the user lookup
     * @return UserDetails Spring Security user details object
     * @throws UsernameNotFoundException if user is not found
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsernameAndTenantId(String username, UUID tenantId) 
            throws UsernameNotFoundException {
        
        log.debug("Loading user details for username: {} in tenant: {}", username, tenantId);
        
        UserEntity user;
        try {
            user = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                    .orElseThrow(() -> {
                        log.warn("User not found: username={}, tenantId={}", username, tenantId);
                        return new UsernameNotFoundException(
                            String.format("Usuario no encontrado con username/email '%s' en el tenant '%s'", username, tenantId)
                        );
                    });
        } catch (org.springframework.dao.IncorrectResultSizeDataAccessException e) {
            log.error("Ambiguous user lookup for username/email={} in tenant={}", username, tenantId, e);
            throw new UsernameNotFoundException("Error interno: múltiples usuarios coinciden; contacta al administrador.");
        }

        validateUserState(user);
        
        log.debug("Successfully loaded user: {} with {} roles", 
                 user.getUsername(), user.getRoles().size());
        
        return CustomUserPrincipal.create(user);
    }

    /**
     * Loads user details by user ID and tenant ID
     * 
     * This method is useful for loading user details when you have
     * the user ID (e.g., from a JWT token) rather than username.
     * 
     * @param userId User ID to load user details for
     * @param tenantId Tenant ID to scope the user lookup
     * @return UserDetails Spring Security user details object
     * @throws UsernameNotFoundException if user is not found
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByIdAndTenantId(UUID userId, UUID tenantId) 
            throws UsernameNotFoundException {
        
        log.debug("Loading user details for userId: {} in tenant: {}", userId, tenantId);
        
        UserEntity user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> {
                    log.warn("User not found: userId={}, tenantId={}", userId, tenantId);
                    return new UsernameNotFoundException(
                        String.format("User not found with ID: %s in tenant: %s", userId, tenantId)
                    );
                });

        validateUserState(user);
        
        log.debug("Successfully loaded user by ID: {} with {} roles", 
                 user.getUsername(), user.getRoles().size());
        
        return CustomUserPrincipal.create(user);
    }

    /**
     * Validates the state of a user entity before creating UserDetails
     * 
     * Performs various checks to ensure the user is in a valid state
     * for authentication, including active status and account locks.
     * 
     * @param user UserEntity to validate
     * @throws UsernameNotFoundException if user is in invalid state
     */
    private void validateUserState(UserEntity user) {
        if (!user.getIsActive()) {
            log.warn("Attempt to load inactive user: {}", user.getUsername());
            throw new UsernameNotFoundException("User account is disabled");
        }

        if (!user.isAccountNonLocked()) {
            log.warn("Attempt to load locked user: {}", user.getUsername());
            throw new UsernameNotFoundException("User account is locked");
        }

        if (user.getRoles().isEmpty()) {
            log.warn("User {} has no roles assigned", user.getUsername());
        }
    }

    /**
     * Checks if a user exists by username in the specified tenant
     * 
     * This method can be used for user existence checks without loading
     * full user details, which can be more efficient for certain operations.
     * 
     * @param username Username to check
     * @param tenantId Tenant ID to scope the check
     * @return boolean true if user exists and is active
     */
    @Transactional(readOnly = true)
    public boolean userExists(String username, UUID tenantId) {
        try {
            UserEntity user = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                    .orElse(null);
            return user != null && user.getIsActive();
        } catch (Exception e) {
            log.error("Error checking user existence for username: {} in tenant: {}", username, tenantId, e);
            return false;
        }
    }

    /**
     * Gets user details without full authentication context
     * 
     * This method can be used for operations that need user information
     * but don't require full Spring Security authentication setup.
     * 
     * @param username Username to get details for
     * @param tenantId Tenant ID to scope the lookup
     * @return CustomUserPrincipal user principal or null if not found
     */
    @Transactional(readOnly = true)
    public CustomUserPrincipal getUserDetails(String username, UUID tenantId) {
        try {
            UserEntity user = userRepository.findByUsernameOrEmailAndTenantId(username, tenantId)
                    .orElse(null);
            
            if (user != null && user.getIsActive()) {
                return CustomUserPrincipal.create(user);
            }
            
            return null;
        } catch (Exception e) {
            log.error("Error getting user details for username: {} in tenant: {}", username, tenantId, e);
            return null;
        }
    }
}