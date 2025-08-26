package com.nexuscore.auth.model;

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
 * Role entity for NexusCore Academic platform role-based access control system.
 * 
 * This entity represents a role in the system and contains all role-related
 * information including permissions, users, and role metadata.
 * 
 * Features implemented:
 * - Multi-tenant support with tenant isolation
 * - Many-to-many relationships with users and permissions
 * - System roles vs custom roles differentiation
 * - Role hierarchy support (future enhancement)
 * - Audit fields for creation and modification tracking
 * - Soft delete capability for data integrity
 * 
 * Role types:
 * - System roles: Predefined roles that cannot be deleted (ADMIN, USER, etc.)
 * - Custom roles: Tenant-specific roles that can be created and modified
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "roles",
    indexes = {
        @Index(name = "idx_role_name", columnList = "name"),
        @Index(name = "idx_tenant_role_name", columnList = "tenant_id, name"),
        @Index(name = "idx_role_code", columnList = "code"),
        @Index(name = "idx_system_role", columnList = "is_system_role")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_tenant_role_name", columnNames = {"tenant_id", "name"}),
        @UniqueConstraint(name = "uk_tenant_role_code", columnNames = {"tenant_id", "code"})
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"users", "permissions"})
public class RoleEntity {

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
     * Each role belongs to a specific tenant (school/institution)
     * System roles may have null tenant ID (global roles)
     */
    @Column(name = "tenant_id")
    private UUID tenantId;

    /**
     * Human-readable name of the role
     * Must be unique within the tenant
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Machine-readable code for the role
     * Used for programmatic role identification
     * Must be unique within the tenant
     */
    @Column(name = "code", nullable = false, length = 50)
    private String code;

    /**
     * Detailed description of the role and its purpose
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * Whether this is a system-defined role
     * System roles cannot be deleted and have restricted modifications
     */
    @Column(name = "is_system_role", nullable = false)
    @Builder.Default
    private Boolean isSystemRole = false;

    /**
     * Whether the role is currently active
     * Inactive roles cannot be assigned to users
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Priority/level of the role for hierarchy
     * Higher numbers indicate higher priority
     * Used for role inheritance and conflict resolution
     */
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private Integer priority = 0;

    /**
     * Color code for UI representation
     * Hexadecimal color code for role visualization
     */
    @Column(name = "color", length = 7)
    private String color;

    /**
     * Icon identifier for UI representation
     * Font icon class or identifier for role visualization
     */
    @Column(name = "icon", length = 50)
    private String icon;

    /**
     * Whether this role is assignable to users
     * Some roles might be for internal use only
     */
    @Column(name = "is_assignable", nullable = false)
    @Builder.Default
    private Boolean isAssignable = true;

    /**
     * Whether this role should be visible in role selection
     * Hidden roles are used for internal purposes
     */
    @Column(name = "is_visible", nullable = false)
    @Builder.Default
    private Boolean isVisible = true;

    /**
     * Maximum number of users that can have this role
     * Null means unlimited
     */
    @Column(name = "max_users")
    private Integer maxUsers;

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
     * Users assigned to this role
     * Many-to-many relationship for role-based access control
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<UserEntity> users = new HashSet<>();

    /**
     * Permissions granted by this role
     * Many-to-many relationship for permission management
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id"),
        indexes = {
            @Index(name = "idx_role_permissions_role", columnList = "role_id"),
            @Index(name = "idx_role_permissions_permission", columnList = "permission_id")
        }
    )
    @Builder.Default
    private Set<PermissionEntity> permissions = new HashSet<>();

    /**
     * Adds a permission to this role
     * 
     * @param permission Permission to add
     */
    public void addPermission(PermissionEntity permission) {
        this.permissions.add(permission);
        permission.getRoles().add(this);
    }

    /**
     * Removes a permission from this role
     * 
     * @param permission Permission to remove
     */
    public void removePermission(PermissionEntity permission) {
        this.permissions.remove(permission);
        permission.getRoles().remove(this);
    }

    /**
     * Adds a user to this role
     * 
     * @param user User to assign this role to
     */
    public void addUser(UserEntity user) {
        this.users.add(user);
        user.getRoles().add(this);
    }

    /**
     * Removes a user from this role
     * 
     * @param user User to remove this role from
     */
    public void removeUser(UserEntity user) {
        this.users.remove(user);
        user.getRoles().remove(this);
    }

    /**
     * Checks if this role has a specific permission
     * 
     * @param permissionName Name of the permission to check
     * @return true if role has the permission, false otherwise
     */
    public boolean hasPermission(String permissionName) {
        return permissions.stream()
            .anyMatch(permission -> permission.getName().equals(permissionName) && permission.getIsActive());
    }

    /**
     * Checks if this role has any of the specified permissions
     * 
     * @param permissionNames Set of permission names to check
     * @return true if role has at least one of the permissions, false otherwise
     */
    public boolean hasAnyPermission(Set<String> permissionNames) {
        return permissions.stream()
            .filter(permission -> permission.getIsActive())
            .anyMatch(permission -> permissionNames.contains(permission.getName()));
    }

    /**
     * Checks if this role has all of the specified permissions
     * 
     * @param permissionNames Set of permission names to check
     * @return true if role has all the permissions, false otherwise
     */
    public boolean hasAllPermissions(Set<String> permissionNames) {
        Set<String> rolePermissions = permissions.stream()
            .filter(permission -> permission.getIsActive())
            .map(PermissionEntity::getName)
            .collect(java.util.stream.Collectors.toSet());
        
        return rolePermissions.containsAll(permissionNames);
    }

    /**
     * Gets the count of active users assigned to this role
     * 
     * @return Number of active users with this role
     */
    public long getActiveUserCount() {
        return users.stream()
            .filter(user -> user.getIsActive())
            .count();
    }

    /**
     * Gets the count of active permissions in this role
     * 
     * @return Number of active permissions
     */
    public long getActivePermissionCount() {
        return permissions.stream()
            .filter(permission -> permission.getIsActive())
            .count();
    }

    /**
     * Checks if role can be assigned to more users
     * 
     * @return true if role can accept more users, false if at maximum capacity
     */
    public boolean canAssignMoreUsers() {
        if (maxUsers == null) {
            return true; // Unlimited
        }
        return getActiveUserCount() < maxUsers;
    }

    /**
     * Checks if this role is deletable
     * System roles and roles with active users typically cannot be deleted
     * 
     * @return true if role can be deleted, false otherwise
     */
    public boolean isDeletable() {
        return !isSystemRole && getActiveUserCount() == 0;
    }

    /**
     * Checks if this role is modifiable
     * System roles have restricted modifications
     * 
     * @return true if role can be modified, false otherwise
     */
    public boolean isModifiable() {
        return !isSystemRole;
    }

    /**
     * Gets display name for the role
     * Returns name with fallback to code
     * 
     * @return Display-friendly name for the role
     */
    public String getDisplayName() {
        return name != null ? name : code;
    }

    /**
     * Clears all permissions from this role
     * Used for bulk permission updates
     */
    public void clearPermissions() {
        for (PermissionEntity permission : new HashSet<>(permissions)) {
            removePermission(permission);
        }
    }

    /**
     * Replaces all permissions with a new set
     * 
     * @param newPermissions Set of permissions to assign to this role
     */
    public void setPermissions(Set<PermissionEntity> newPermissions) {
        clearPermissions();
        for (PermissionEntity permission : newPermissions) {
            addPermission(permission);
        }
    }

    /**
     * Creates a copy of this role for duplication purposes
     * Excludes ID, timestamps, and user associations
     * 
     * @return New role entity with copied attributes
     */
    public RoleEntity copy() {
        return RoleEntity.builder()
            .tenantId(this.tenantId)
            .name(this.name + " (Copy)")
            .code(this.code + "_COPY")
            .description(this.description)
            .isSystemRole(false)
            .isActive(this.isActive)
            .priority(this.priority)
            .color(this.color)
            .icon(this.icon)
            .isAssignable(this.isAssignable)
            .isVisible(this.isVisible)
            .maxUsers(this.maxUsers)
            .permissions(new HashSet<>(this.permissions))
            .build();
    }
}