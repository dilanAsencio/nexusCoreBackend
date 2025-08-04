package com.nexuscore.common.repository;

import com.nexuscore.common.model.CustomAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for custom attribute templates.
 */
@Repository
public interface CustomAttributeRepository extends JpaRepository<CustomAttribute, UUID> {

    /**
     * Lists active attributes for an entity/tenant, ordered by displayOrder.
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndActiveOrderByDisplayOrder(
        String entityType, UUID tenantId, boolean active);

    /**
     * Unordered version (for existence validation, for example).
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndActive(
        String entityType, UUID tenantId, boolean active);

    /**
     * Lists all attributes for an entity/tenant (active and inactive).
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdOrderByDisplayOrder(
        String entityType, UUID tenantId);

    /**
     * Gets an active attribute by entity, name, and tenant.
     */
    Optional<CustomAttribute> findByEntityTypeAndNameAndTenantIdAndActive(
        String entityType, String name, UUID tenantId, boolean active);

    /**
     * Gets an attribute by entity, name, and tenant (without active filter).
     */
    Optional<CustomAttribute> findByEntityTypeAndNameAndTenantId(
        String entityType, String name, UUID tenantId);

    /**
     * Checks if an active attribute with that name exists for the entity and tenant.
     */
    boolean existsByEntityTypeAndNameAndTenantIdAndActive(
        String entityType, String name, UUID tenantId, boolean active);

    /**
     * Checks if an attribute with that name exists for the entity and tenant (without active filter).
     */
    boolean existsByEntityTypeAndNameAndTenantId(
        String entityType, String name, UUID tenantId);

    /**
     * Finds attributes by category.
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndCategoryAndActiveOrderByDisplayOrder(
        String entityType, UUID tenantId, String category, boolean active);

    /**
     * Finds required attributes.
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndRequiredAndActiveOrderByDisplayOrder(
        String entityType, UUID tenantId, boolean required, boolean active);

    /**
     * Finds searchable attributes.
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndSearchableAndActiveOrderByDisplayOrder(
        String entityType, UUID tenantId, boolean searchable, boolean active);

    /**
     * Counts active attributes by entity and tenant.
     */
    long countByEntityTypeAndTenantIdAndActive(String entityType, UUID tenantId, boolean active);

    /**
     * Gets the maximum displayOrder for an entity and tenant.
     */
    @Query("SELECT COALESCE(MAX(ca.displayOrder), 0) FROM CustomAttribute ca " +
           "WHERE ca.entityType = :entityType AND ca.tenantId = :tenantId")
    Integer findMaxDisplayOrderByEntityTypeAndTenantId(
        @Param("entityType") String entityType, 
        @Param("tenantId") UUID tenantId);

    /**
     * Finds attributes by data type.
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndDataTypeAndActiveOrderByDisplayOrder(
        String entityType, UUID tenantId, String dataType, boolean active);

    /**
     * Checks if an attribute with the same name exists, excluding a specific ID.
     * Useful for update validations.
     */
    @Query("SELECT COUNT(ca) > 0 FROM CustomAttribute ca " +
           "WHERE ca.entityType = :entityType " +
           "AND ca.name = :name " +
           "AND ca.tenantId = :tenantId " +
           "AND ca.id != :excludeId")
    boolean existsByEntityTypeAndNameAndTenantIdAndIdNot(
        @Param("entityType") String entityType,
        @Param("name") String name,
        @Param("tenantId") UUID tenantId,
        @Param("excludeId") UUID excludeId);

    /**
     * Finds sensitive attributes (for audit/security).
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndSensitiveAndActiveOrderByDisplayOrder(
        String entityType, UUID tenantId, boolean sensitive, boolean active);

    /**
     * Finds by partial name (useful for autocomplete).
     */
    List<CustomAttribute> findByEntityTypeAndTenantIdAndNameContainingIgnoreCaseAndActiveOrderByName(
        String entityType, UUID tenantId, String namePattern, boolean active);
}