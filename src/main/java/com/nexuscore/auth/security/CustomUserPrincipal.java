package com.nexuscore.auth.security;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.common.security.TenantAwarePrincipal;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Custom User Principal implementation for NexusCore Academic platform
 * 
 * This class implements Spring Security's UserDetails interface and serves
 * as the authenticated user representation throughout the security context.
 * It wraps the UserEntity and provides additional security-related information
 * including multi-tenant context and role-based authorities.
 */
@Data
@RequiredArgsConstructor
public class CustomUserPrincipal implements UserDetails, TenantAwarePrincipal {

    private final UserEntity user;

    /**
     * Creates a CustomUserPrincipal from a UserEntity
     * 
     * @param user UserEntity to wrap in the principal
     * @return CustomUserPrincipal instance
     */
    public static CustomUserPrincipal create(UserEntity user) {
        return new CustomUserPrincipal(user);
    }

    /**
     * Gets the user's unique identifier
     * 
     * @return UUID user identifier
     */
    public UUID getId() {
        return user.getId();
    }

    /**
     * Gets the user's tenant identifier for multi-tenant context
     * 
     * @return UUID tenant identifier
     */
    @Override
    public UUID getTenantId() {
        return user.getTenantId();
    }

    /**
     * Gets the user's email address
     * 
     * @return String email address
     */
    public String getEmail() {
        return user.getEmail();
    }

    /**
     * Gets the user's full name
     * 
     * @return String full name (first + last name)
     */
    public String getFullName() {
        return user.getFullName();
    }

    /**
     * Checks if this is the user's first login
     * 
     * @return boolean true if first login, false otherwise
     */
    public boolean isFirstLogin() {
        return user.getIsFirstLogin();
    }

    /**
     * Returns the authorities granted to the user
     * 
     * Converts user roles and their associated permissions into Spring Security
     * GrantedAuthority objects. Uses both ROLE_ prefixed authorities for roles
     * and direct permission authorities.
     * 
     * @return Collection<GrantedAuthority> user's authorities
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .flatMap(role -> {
                    List<GrantedAuthority> authorities = role.getPermissions().stream()
                            .map(permission -> new SimpleGrantedAuthority(permission.getName()))
                            .collect(Collectors.toList());

                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));

                    return authorities.stream();
                })
                .collect(Collectors.toList());
    }

    /**
     * Returns the password used to authenticate the user
     * 
     * @return String encrypted password
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * Returns the username used to authenticate the user
     * 
     * @return String username
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     * Indicates whether the user's account has expired
     * 
     * For NexusCore, accounts don't expire based on time alone,
     * but could be extended to check subscription status.
     * 
     * @return boolean true if account is non-expired
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indicates whether the user is locked or unlocked
     * 
     * Uses the account locking mechanism from UserEntity which includes
     * both manual locks and automatic locks from failed login attempts.
     * 
     * @return boolean true if account is non-locked
     */
    @Override
    public boolean isAccountNonLocked() {
        return user.isAccountNonLocked();
    }

    /**
     * Indicates whether the user's credentials (password) has expired
     * 
     * For NexusCore, credentials don't expire automatically,
     * but this could be extended for password aging policies.
     * 
     * @return boolean true if credentials are non-expired
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indicates whether the user is enabled or disabled
     * 
     * Uses the isActive flag from UserEntity to determine if
     * the user account is currently enabled.
     * 
     * @return boolean true if user is enabled
     */
    @Override
    public boolean isEnabled() {
        return user.getIsActive();
    }

    /**
     * Checks if user has a specific role
     * 
     * @param roleName Name of the role to check
     * @return boolean true if user has the role
     */
    public boolean hasRole(String roleName) {
        return user.hasRole(roleName);
    }

    /**
     * Checks if user has a specific permission
     * 
     * @param permissionName Name of the permission to check
     * @return boolean true if user has the permission
     */
    public boolean hasPermission(String permissionName) {
        return getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(permissionName));
    }

    /**
     * Gets all role names for the user
     * 
     * @return List<String> list of role names
     */
    public List<String> getRoleNames() {
        return user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toList());
    }

    /**
     * Gets all permission names for the user
     * 
     * @return List<String> list of permission names
     */
    public List<String> getPermissionNames() {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName())
                .distinct()
                .collect(Collectors.toList());
    }
}