package com.nexuscore.auth.model;

import com.nexuscore.common.model.StatusEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * User entity for NexusCore Academic platform authentication system.
 * 
 * This entity represents a user in the system and contains all
 * authentication-related
 * information including credentials, security settings, and account status.
 * 
 * Features implemented:
 * - Multi-tenant support with tenant isolation
 * - Account security with failed login tracking
 * - Password reset functionality with secure tokens
 * - First login detection for password change requirements
 * - Role-based permissions through many-to-many relationships
 * - Audit fields for creation and modification tracking
 * 
 * Security considerations:
 * - Passwords are stored encrypted (handled by service layer)
 * - Sensitive fields are excluded from toString() to prevent logging
 * - Failed login attempts are tracked for account lockout
 * - Password reset tokens have expiration timestamps
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_username", columnList = "username"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_tenant_username", columnList = "tenant_id, username"),
        @Index(name = "idx_password_reset_token", columnList = "password_reset_token")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_tenant_username", columnNames = { "tenant_id", "username" }),
        @UniqueConstraint(name = "uk_tenant_email", columnNames = { "tenant_id", "email" })
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = { "password", "passwordResetToken", "roles" }) // Exclude sensitive data from toString
public class UserEntity {

    /**
     * Primary key - UUID for better security and distribution
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    @EqualsAndHashCode.Include
    private UUID id;

    /**
     * Tenant ID for multi-tenant isolation
     * Each user belongs to a specific tenant (school/institution)
     */
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    /**
     * Username for authentication
     * Must be unique within the tenant
     */
    @Column(name = "username", nullable = false, length = 50)
    private String username;

    /**
     * Email address for communication and alternative login
     * Must be unique within the tenant
     */
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    /**
     * Encrypted password
     * Stored using BCrypt or similar strong hashing algorithm
     */
    @Column(name = "password")
    private String password;

    /**
     * First name of the user
     */
    @Column(name = "first_name", length = 100)
    private String firstName;

    /**
     * Last name of the user
     */
    @Column(name = "last_name", length = 100)
    private String lastName;

    /**
     * Whether the user account is active
     * Inactive users cannot login
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Whether this is the user's first login
     * When true, user should be prompted to change password
     */
    @Column(name = "is_first_login", nullable = false)
    @Builder.Default
    private Boolean isFirstLogin = true;

    /**
     * Whether the user's email has been verified
     */
    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    /**
     * Number of consecutive failed login attempts
     * Used for account lockout security
     */
    @Column(name = "failed_attempts", nullable = false)
    @Builder.Default
    private Integer failedAttempts = 0;

    /**
     * Timestamp of the last failed login attempt
     * Used to calculate lockout duration
     */
    @Column(name = "last_failed_login")
    private LocalDateTime lastFailedLogin;

    /**
     * Timestamp of the last successful login
     * For audit and security monitoring
     */
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    /**
     * Timestamp when password was last changed
     * For password expiration policies
     */
    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    /**
     * Secure token for password reset
     * Generated when user requests password reset
     */
    @Column(name = "password_reset_token")
    private String passwordResetToken;

    /**
     * Expiration timestamp for password reset token
     * Tokens expire for security
     */
    @Column(name = "password_reset_token_expiry")
    private LocalDateTime passwordResetTokenExpiry;

    /**
     * Token for email verification
     * Generated when user registers or changes email
     */
    @Column(name = "email_verification_token")
    private String emailVerificationToken;

    /**
     * Expiration timestamp for email verification token
     */
    @Column(name = "email_verification_token_expiry")
    private LocalDateTime emailVerificationTokenExpiry;

    /**
     * Record creation timestamp
     * Automatically set when entity is first persisted
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Record last update timestamp
     * Automatically updated when entity is modified
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * ID of user who created this record
     * For audit purposes
     */
    @Column(name = "created_by")
    private UUID createdBy;

    /**
     * ID of user who last updated this record
     * For audit purposes
     */
    @Column(name = "updated_by")
    private UUID updatedBy;

    /**
     * Roles assigned to this user
     * Many-to-many relationship for role-based access control
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"), indexes = {
            @Index(name = "idx_user_roles_user", columnList = "user_id"),
            @Index(name = "idx_user_roles_role", columnList = "role_id")
    })
    @Builder.Default
    private Set<RoleEntity> roles = new HashSet<>();

    /**
     * Adds a role to the user
     * 
     * @param role Role to add
     */
    public void addRole(RoleEntity role) {
        this.roles.add(role);
        role.getUsers().add(this);
    }

    /**
     * Removes a role from the user
     * 
     * @param role Role to remove
     */
    public void removeRole(RoleEntity role) {
        this.roles.remove(role);
        role.getUsers().remove(this);
    }

    /**
     * Gets full name by combining first and last names
     * 
     * @return Full name string
     */
    public String getFullName() {
        if (firstName == null && lastName == null) {
            return username;
        }
        if (firstName == null) {
            return lastName;
        }
        if (lastName == null) {
            return firstName;
        }
        return firstName + " " + lastName;
    }

    /**
     * Checks if account is locked based on failed attempts and lockout duration
     * 
     * @param maxFailedAttempts      Maximum allowed failed attempts
     * @param lockoutDurationMinutes Lockout duration in minutes
     * @return true if account is currently locked
     */
    public boolean isAccountLocked(int maxFailedAttempts, int lockoutDurationMinutes) {
        if (failedAttempts < maxFailedAttempts) {
            return false;
        }

        if (lastFailedLogin == null) {
            return false;
        }

        LocalDateTime unlockTime = lastFailedLogin.plusMinutes(lockoutDurationMinutes);
        return LocalDateTime.now().isBefore(unlockTime);
    }

    /**
     * Resets failed login attempts
     * Called after successful login or manual unlock
     */
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
        this.lastFailedLogin = null;
    }

    /**
     * Increments failed login attempts
     * Called after failed login attempt
     */
    public void incrementFailedAttempts() {
        this.failedAttempts++;
        this.lastFailedLogin = LocalDateTime.now();
    }

    /**
     * Checks if password reset token is valid and not expired
     * 
     * @return true if token is valid and not expired
     */
    public boolean isPasswordResetTokenValid() {
        return passwordResetToken != null &&
                passwordResetTokenExpiry != null &&
                passwordResetTokenExpiry.isAfter(LocalDateTime.now());
    }

    /**
     * Checks if email verification token is valid and not expired
     * 
     * @return true if token is valid and not expired
     */
    public boolean isEmailVerificationTokenValid() {
        return emailVerificationToken != null &&
                emailVerificationTokenExpiry != null &&
                emailVerificationTokenExpiry.isAfter(LocalDateTime.now());
    }

    /**
     * Clears password reset token and expiry
     * Called after successful password reset
     */
    public void clearPasswordResetToken() {
        this.passwordResetToken = null;
        this.passwordResetTokenExpiry = null;
    }

    /**
     * Clears email verification token and expiry
     * Called after successful email verification
     */
    public void clearEmailVerificationToken() {
        this.emailVerificationToken = null;
        this.emailVerificationTokenExpiry = null;
    }

    /**
     * Sets password reset token with expiration
     * 
     * @param token       Reset token
     * @param expiryHours Hours until token expires
     */
    public void setPasswordResetToken(String token, int expiryHours) {
        this.passwordResetToken = token;
        this.passwordResetTokenExpiry = LocalDateTime.now().plusHours(expiryHours);
    }

    /**
     * Sets email verification token with expiration
     * 
     * @param token       Verification token
     * @param expiryHours Hours until token expires
     */
    public void setEmailVerificationToken(String token, int expiryHours) {
        this.emailVerificationToken = token;
        this.emailVerificationTokenExpiry = LocalDateTime.now().plusHours(expiryHours);
    }

    /**
     * Marks user as having completed first login
     * Called after user changes initial password
     */
    public void completeFirstLogin() {
        this.isFirstLogin = false;
        this.passwordChangedAt = LocalDateTime.now();
    }

    /**
     * Updates last login timestamp
     * Called after successful authentication
     */
    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }

    /**
     * Checks if the user account is currently locked due to failed login attempts.
     * 
     * @param maxFailedAttempts      The maximum number of failed attempts allowed
     *                               before locking the account
     * @param lockoutDurationMinutes The duration in minutes for which the account
     *                               remains locked
     * @return {@code true} if the account is currently locked, {@code false}
     *         otherwise
     */
    public Boolean getIsAccountLocked(int maxFailedAttempts, int lockoutDurationMinutes) {
        return isAccountLocked(maxFailedAttempts, lockoutDurationMinutes);
    }

    /**
     * Checks if account is not locked (inverse of isAccountLocked)
     * Required for Spring Security UserDetails compatibility
     * 
     * @return true if account is not locked
     */
    public Boolean isAccountNonLocked() {
        return !isAccountLocked(3, 15);
    }

    /**
     * Checks if user has a specific role by name
     * 
     * @param roleName Name of the role to check
     * @return true if user has the role
     */
    public boolean hasRole(String roleName) {
        return roles.stream()
                .anyMatch(role -> role.getName().equals(roleName) && role.getIsActive());
    }

    /**
     * Checks if user has a specific role by code
     * 
     * @param roleCode Code of the role to check
     * @return true if user has the role
     */
    public boolean hasRoleByCode(String roleCode) {
        return roles.stream()
                .anyMatch(role -> role.getCode().equals(roleCode) && role.getIsActive());
    }

    /**
     * Contraseña temporal generada para first login
     * Se almacena hasheada como la contraseña normal
     */
    @Column(name = "temporary_password")
    private String temporaryPassword;

    /**
     * Expiración de la contraseña temporal (opcional)
     */
    @Column(name = "temporary_password_expiry")
    private LocalDateTime temporaryPasswordExpiry;

    /**
     * Indica si la contraseña temporal ya fue enviada por email
     */
    @Column(name = "temporary_password_sent")
    private Boolean temporaryPasswordSent = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", foreignKey = @ForeignKey(name = "users_status_id_fkey"))
    private StatusEntity status;
}