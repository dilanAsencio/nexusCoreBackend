package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.InternationalProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for InternationalProgram entity.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Repository
public interface InternationalProgramRepository extends JpaRepository<InternationalProgram, UUID> {

    // ==========================================
    // BASIC CRUD QUERIES
    // ==========================================

    /**
     * Finds an international program by ID and tenant ID
     */
    Optional<InternationalProgram> findByIdAndTenantId(UUID id, UUID tenantId);

    // ==========================================
    // TENANT-SCOPED QUERIES
    // ==========================================

    /**
     * Finds all active international programs for a tenant
     */
    Page<InternationalProgram> findByTenantIdAndIsActiveTrue(UUID tenantId, Pageable pageable);

    /**
     * Finds all international programs for a tenant (including inactive)
     */
    Page<InternationalProgram> findByTenantId(UUID tenantId, Pageable pageable);

    /**
     * Finds all international programs for a specific campus and tenant
     */
    Page<InternationalProgram> findByCampusIdAndTenantIdAndIsActiveTrue(
            UUID campusId, UUID tenantId, Pageable pageable);

    /**
     * Finds all international programs for a specific campus and tenant (including inactive)
     */
    List<InternationalProgram> findByCampusIdAndTenantId(UUID campusId, UUID tenantId);

    // ==========================================
    // PUBLIC API QUERIES
    // ==========================================

    /**
     * Finds all publicly visible and active programs for a campus
     * Ordered by display_order ascending
     */
    @Query("SELECT ip FROM InternationalProgram ip " +
           "WHERE ip.campusId = :campusId " +
           "AND ip.tenantId = :tenantId " +
           "AND ip.isVisiblePublic = true " +
           "AND ip.isActive = true " +
           "ORDER BY ip.displayOrder ASC")
    List<InternationalProgram> findByCampusIdAndTenantIdAndIsVisiblePublicTrueAndIsActiveTrue(
            @Param("campusId") UUID campusId,
            @Param("tenantId") UUID tenantId);

    // ==========================================
    // VALIDATION QUERIES
    // ==========================================

    /**
     * Checks if a program with the same type and level exists for a campus
     */
    boolean existsByCampusIdAndProgramTypeIdAndCertificationLevelIdAndTenantId(
            UUID campusId, UUID programTypeId, UUID certificationLevelId, UUID tenantId);

    /**
     * Checks if a program with the same type and level exists for a campus (excluding a specific ID)
     */
    boolean existsByCampusIdAndProgramTypeIdAndCertificationLevelIdAndTenantIdAndIdNot(
            UUID campusId, UUID programTypeId, UUID certificationLevelId, UUID tenantId, UUID excludeId);

    /**
     * Checks if a display order is already used for a campus
     */
    boolean existsByCampusIdAndDisplayOrderAndTenantId(UUID campusId, Integer displayOrder, UUID tenantId);

    /**
     * Checks if a display order is already used for a campus (excluding a specific ID)
     */
    boolean existsByCampusIdAndDisplayOrderAndTenantIdAndIdNot(
            UUID campusId, Integer displayOrder, UUID tenantId, UUID excludeId);

    // ==========================================
    // FILTERING QUERIES
    // ==========================================

    /**
     * Finds programs filtered by campus, program type, and tenant
     */
    @Query("SELECT ip FROM InternationalProgram ip " +
           "WHERE ip.tenantId = :tenantId " +
           "AND (:campusId IS NULL OR ip.campusId = :campusId) " +
           "AND (:programTypeId IS NULL OR ip.programTypeId = :programTypeId) " +
           "AND ip.isActive = true")
    Page<InternationalProgram> findByTenantIdAndFilters(
            @Param("tenantId") UUID tenantId,
            @Param("campusId") UUID campusId,
            @Param("programTypeId") UUID programTypeId,
            Pageable pageable);

    // ==========================================
    // STATISTICS QUERIES
    // ==========================================

    /**
     * Counts programs by program type for a tenant
     */
    @Query("SELECT ip.programTypeId, COUNT(ip) FROM InternationalProgram ip " +
           "WHERE ip.tenantId = :tenantId AND ip.isActive = true " +
           "GROUP BY ip.programTypeId")
    List<Object[]> countByProgramTypeForTenant(@Param("tenantId") UUID tenantId);

    /**
     * Counts campuses with international programs for a tenant
     */
    @Query("SELECT COUNT(DISTINCT ip.campusId) FROM InternationalProgram ip " +
           "WHERE ip.tenantId = :tenantId AND ip.isActive = true AND ip.campusId IS NOT NULL")
    Long countCampusesWithPrograms(@Param("tenantId") UUID tenantId);

    /**
     * Finds the next available display order for a campus
     */
    @Query("SELECT COALESCE(MAX(ip.displayOrder), -1) + 1 FROM InternationalProgram ip " +
           "WHERE ip.campusId = :campusId AND ip.tenantId = :tenantId")
    Integer findNextDisplayOrder(@Param("campusId") UUID campusId, @Param("tenantId") UUID tenantId);
}

