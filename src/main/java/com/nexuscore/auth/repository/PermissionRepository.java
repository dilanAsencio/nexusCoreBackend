package com.nexuscore.auth.repository;

import com.nexuscore.auth.model.PermissionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Repository for permission management in the authentication module
 * 
 * Provides CRUD operations and specialized queries for permissions,
 * with support for management by modules, resources, and actions.
 */
@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, UUID> {

    // ==========================================
    // BASIC QUERIES
    // ==========================================
    
    Optional<PermissionEntity> findByName(String name);
    
    Optional<PermissionEntity> findByResourceAndAction(String resource, String action);
    
    List<PermissionEntity> findByIsActive(Boolean isActive);
    
    Page<PermissionEntity> findByIsActive(Boolean isActive, Pageable pageable);

    // ==========================================
    // MODULE QUERIES
    // ==========================================
    
    List<PermissionEntity> findByModuleAndIsActive(String module, Boolean isActive);
    
    List<PermissionEntity> findByModuleInAndIsActive(Set<String> modules, Boolean isActive);

    // ==========================================
    // RESOURCE QUERIES
    // ==========================================
    
    List<PermissionEntity> findByResourceAndIsActive(String resource, Boolean isActive);
    
    List<PermissionEntity> findByResourceInAndIsActive(Set<String> resources, Boolean isActive);

    // ==========================================
    // ACTION QUERIES
    // ==========================================
    
    List<PermissionEntity> findByActionAndIsActive(String action, Boolean isActive);
    
    List<PermissionEntity> findByActionInAndIsActive(Set<String> actions, Boolean isActive);

    // ==========================================
    // SYSTEM PERMISSION QUERIES
    // ==========================================
    
    List<PermissionEntity> findByIsSystemPermissionAndIsActive(Boolean isSystemPermission, Boolean isActive);

    // ==========================================
    // ROLE-RELATED QUERIES
    // ==========================================
    
    @Query("SELECT p FROM PermissionEntity p JOIN p.roles r WHERE r.id = :roleId AND p.isActive = true")
    List<PermissionEntity> findByRoleId(@Param("roleId") UUID roleId);
    
    @Query("SELECT p FROM PermissionEntity p JOIN p.roles r WHERE r.id IN :roleIds AND p.isActive = true")
    List<PermissionEntity> findByRoleIds(@Param("roleIds") Set<UUID> roleIds);
    
    @Query("SELECT DISTINCT p FROM PermissionEntity p JOIN p.roles r JOIN r.users u " +
           "WHERE u.id = :userId AND p.isActive = true")
    List<PermissionEntity> findByUserId(@Param("userId") UUID userId);

    // ==========================================
    // SEARCH QUERIES
    // ==========================================
    
    @Query("SELECT p FROM PermissionEntity p WHERE " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.resource) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.module) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<PermissionEntity> searchPermissions(@Param("search") String search, Pageable pageable);

    // ==========================================
    // COMPLEX QUERIES
    // ==========================================
    
    @Query("SELECT p FROM PermissionEntity p WHERE p.module = :module " +
           "AND p.resource = :resource AND p.isActive = true")
    List<PermissionEntity> findByModuleAndResource(@Param("module") String module, 
                                                   @Param("resource") String resource);
    
    @Query("SELECT p FROM PermissionEntity p WHERE " +
           "(:module IS NULL OR p.module = :module) AND " +
           "(:resource IS NULL OR p.resource = :resource) AND " +
           "(:action IS NULL OR p.action = :action) AND " +
           "p.isActive = true")
    List<PermissionEntity> findByOptionalCriteria(@Param("module") String module, 
                                                  @Param("resource") String resource, 
                                                  @Param("action") String action);

    // ==========================================
    // STATISTICS QUERIES
    // ==========================================
    
    @Query("SELECT COUNT(p) FROM PermissionEntity p WHERE p.isActive = true")
    Long countActivePermissions();
    
    @Query("SELECT p.module, COUNT(p) FROM PermissionEntity p WHERE p.isActive = true GROUP BY p.module")
    List<Object[]> getPermissionCountByModule();
    
    @Query("SELECT p.resource, COUNT(p) FROM PermissionEntity p WHERE p.isActive = true GROUP BY p.resource")
    List<Object[]> getPermissionCountByResource();
    
    @Query("SELECT COUNT(DISTINCT r) FROM PermissionEntity p JOIN p.roles r WHERE p.id = :permissionId")
    Long countRolesByPermissionId(@Param("permissionId") UUID permissionId);

    // ==========================================
    // VALIDATION QUERIES
    // ==========================================
    
    boolean existsByName(String name);
    
    boolean existsByResourceAndAction(String resource, String action);
    
    boolean existsByNameAndIdNot(String name, UUID id);
    
    boolean existsByResourceAndActionAndIdNot(String resource, String action, UUID id);

    // ==========================================
    // BATCH OPERATIONS
    // ==========================================
    
    @Modifying
    @Query("UPDATE PermissionEntity p SET p.isActive = :isActive " +
           "WHERE p.id IN :permissionIds AND p.isSystemPermission = false")
    int bulkUpdateActiveStatus(@Param("permissionIds") List<UUID> permissionIds, 
                               @Param("isActive") Boolean isActive);

    // ==========================================
    // LOGICAL DELETION (SOFT DELETE)
    // ==========================================
    
    @Modifying
    @Query("UPDATE PermissionEntity p SET p.isActive = false, p.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE p.id = :id AND p.isSystemPermission = false")
    int softDeleteById(@Param("id") UUID id);

    // ==========================================
    // HIERARCHY AND DEPENDENCY QUERIES
    // ==========================================
    
    @Query("SELECT DISTINCT p FROM PermissionEntity p WHERE p.module IN " +
           "(SELECT DISTINCT p2.module FROM PermissionEntity p2 WHERE p2.id IN :permissionIds)")
    List<PermissionEntity> findRelatedPermissionsByModule(@Param("permissionIds") Set<UUID> permissionIds);
}