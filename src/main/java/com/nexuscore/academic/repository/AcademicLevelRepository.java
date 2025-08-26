package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.AcademicLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for academic level management
 * 
 * Provides CRUD operations and specialized queries for academic levels,
 * with support for multi-tenant isolation and campus branch-specific filtering.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface AcademicLevelRepository extends JpaRepository<AcademicLevel, UUID> {

    // ==========================================
    // BASIC CRUD QUERIES
    // ==========================================

    /**
     * Finds academic level by ID within tenant scope
     * 
     * @param id Academic level ID
     * @param tenantId Tenant ID
     * @return Optional academic level
     */
    Optional<AcademicLevel> findByIdAndTenantId(UUID id, UUID tenantId);

    /**
     * Finds academic level by ID and campus branch within tenant scope
     * 
     * @param id Academic level ID
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @return Optional academic level
     */
    Optional<AcademicLevel> findByIdAndCampusBranchIdAndTenantId(UUID id, UUID campusBranchId, UUID tenantId);

    // ==========================================
    // TENANT-SCOPED QUERIES
    // ==========================================

    /**
     * Finds all active academic levels for a tenant
     * 
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByTenantIdAndIsActiveTrue(UUID tenantId, Pageable pageable);

    /**
     * Finds all academic levels for a tenant (including inactive)
     * 
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByTenantId(UUID tenantId, Pageable pageable);

    /**
     * Finds all active academic levels for a tenant as a list
     * 
     * @param tenantId Tenant ID
     * @return List of academic levels
     */
    List<AcademicLevel> findByTenantIdAndIsActiveTrueOrderByLevelOrder(UUID tenantId);

    // ==========================================
    // CAMPUS BRANCH-SCOPED QUERIES
    // ==========================================

    /**
     * Finds all active academic levels for a specific campus branch
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByCampusBranchIdAndTenantIdAndIsActiveTrue(UUID campusBranchId, UUID tenantId, Pageable pageable);

    /**
     * Finds all academic levels for a specific campus branch (including inactive)
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByCampusBranchIdAndTenantId(UUID campusBranchId, UUID tenantId, Pageable pageable);

    /**
     * Finds all active academic levels for a campus branch ordered by level order
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @return List of academic levels
     */
    List<AcademicLevel> findByCampusBranchIdAndTenantIdAndIsActiveTrueOrderByLevelOrder(UUID campusBranchId, UUID tenantId);

    // ==========================================
    // VALIDATION QUERIES
    // ==========================================

    /**
     * Checks if a code exists for a campus branch within tenant
     * 
     * @param code Academic level code
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @return true if code exists
     */
    boolean existsByCodeAndCampusBranchIdAndTenantId(String code, UUID campusBranchId, UUID tenantId);

    /**
     * Checks if a code exists for a campus branch within tenant excluding specific level
     * 
     * @param code Academic level code
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param levelId Academic level ID to exclude
     * @return true if code exists for another level
     */
    boolean existsByCodeAndCampusBranchIdAndTenantIdAndIdNot(String code, UUID campusBranchId, UUID tenantId, UUID levelId);

    /**
     * Checks if a level order exists for a campus branch within tenant
     * 
     * @param levelOrder Level order number
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @return true if level order exists
     */
    boolean existsByLevelOrderAndCampusBranchIdAndTenantId(Integer levelOrder, UUID campusBranchId, UUID tenantId);

    /**
     * Checks if a level order exists for a campus branch within tenant excluding specific level
     * 
     * @param levelOrder Level order number
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param levelId Academic level ID to exclude
     * @return true if level order exists for another level
     */
    boolean existsByLevelOrderAndCampusBranchIdAndTenantIdAndIdNot(Integer levelOrder, UUID campusBranchId, UUID tenantId, UUID levelId);

    // ==========================================
    // SEARCH AND FILTER QUERIES
    // ==========================================

    /**
     * Searches academic levels by name or code within campus branch and tenant
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param search Search term for name or code
     * @param pageable Pagination parameters
     * @return Page of matching academic levels
     */
    @Query("SELECT al FROM AcademicLevel al WHERE al.campusBranchId = :campusBranchId AND al.tenantId = :tenantId " +
           "AND al.isActive = true AND (LOWER(al.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(al.code) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY al.levelOrder")
    Page<AcademicLevel> searchByCampusBranchAndTenant(@Param("campusBranchId") UUID campusBranchId,
                                                     @Param("tenantId") UUID tenantId,
                                                     @Param("search") String search,
                                                     Pageable pageable);

    /**
     * Searches academic levels by name or code within tenant
     * 
     * @param tenantId Tenant ID
     * @param search Search term for name or code
     * @param pageable Pagination parameters
     * @return Page of matching academic levels
     */
    @Query("SELECT al FROM AcademicLevel al WHERE al.tenantId = :tenantId " +
           "AND al.isActive = true AND (LOWER(al.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(al.code) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY al.levelOrder")
    Page<AcademicLevel> searchByTenant(@Param("tenantId") UUID tenantId,
                                      @Param("search") String search,
                                      Pageable pageable);

    // ==========================================
    // STATISTICS QUERIES
    // ==========================================

    /**
     * Counts active academic levels for a campus branch
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @return Count of active academic levels
     */
    Long countByCampusBranchIdAndTenantIdAndIsActiveTrue(UUID campusBranchId, UUID tenantId);

    /**
     * Counts active academic levels for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of active academic levels
     */
    Long countByTenantIdAndIsActiveTrue(UUID tenantId);

    // ==========================================
    // ORDERING QUERIES
    // ==========================================

    /**
     * Finds the next available level order for a campus branch
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @return Next available level order
     */
    @Query("SELECT COALESCE(MAX(al.levelOrder), 0) + 1 FROM AcademicLevel al " +
           "WHERE al.campusBranchId = :campusBranchId AND al.tenantId = :tenantId")
    Integer findNextLevelOrder(@Param("campusBranchId") UUID campusBranchId, @Param("tenantId") UUID tenantId);

    /**
     * Finds academic levels by status within campus branch and tenant
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param status Status to filter by
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByCampusBranchIdAndTenantIdAndStatus(UUID campusBranchId, UUID tenantId, String status, Pageable pageable);

    // ==========================================
    // ADDITIONAL QUERIES FOR UPDATE/DELETE OPERATIONS
    // ==========================================

    /**
     * Counts all academic levels for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of all academic levels
     */
    Long countByTenantId(UUID tenantId);

    /**
     * Checks if a code exists for a tenant excluding specific level
     * 
     * @param code Academic level code
     * @param tenantId Tenant ID
     * @param levelId Academic level ID to exclude
     * @return true if code exists for another level
     */
    boolean existsByCodeAndTenantIdAndIdNot(String code, UUID tenantId, UUID levelId);

    /**
     * Checks if a level order exists for a tenant excluding specific level
     * 
     * @param levelOrder Level order number
     * @param tenantId Tenant ID
     * @param levelId Academic level ID to exclude
     * @return true if level order exists for another level
     */
    boolean existsByLevelOrderAndTenantIdAndIdNot(Integer levelOrder, UUID tenantId, UUID levelId);

    /**
     * Finds grade order distribution for a tenant
     * 
     * @param tenantId Tenant ID
     * @return List of grade order and count pairs
     */
    @Query("SELECT al.levelOrder, COUNT(al) FROM AcademicLevel al WHERE al.tenantId = :tenantId GROUP BY al.levelOrder ORDER BY al.levelOrder")
    List<Object[]> findGradeOrderDistributionByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Finds top academic levels for a tenant
     * 
     * @param tenantId Tenant ID
     * @param limit Maximum number of results
     * @return List of academic levels
     */
    @Query("SELECT al FROM AcademicLevel al WHERE al.tenantId = :tenantId AND al.isActive = true ORDER BY al.levelOrder LIMIT :limit")
    List<AcademicLevel> findTopLevelsByTenantId(@Param("tenantId") UUID tenantId, @Param("limit") int limit);

    /**
     * Counts academic levels created after a specific date
     * 
     * @param tenantId Tenant ID
     * @param date Date to check from
     * @return Count of academic levels
     */
    Long countByTenantIdAndCreatedAtAfter(UUID tenantId, LocalDateTime date);

    /**
     * Counts academic levels updated after a specific date
     * 
     * @param tenantId Tenant ID
     * @param date Date to check from
     * @return Count of academic levels
     */
    Long countByTenantIdAndUpdatedAtAfter(UUID tenantId, LocalDateTime date);

    /**
     * Counts academic grades by level ID (placeholder for future implementation)
     * 
     * @param levelId Academic level ID
     * @return Count of academic grades
     */
    @Query("SELECT 0 FROM AcademicLevel al WHERE al.id = :levelId")
    Long countAcademicGradesByLevelId(@Param("levelId") UUID levelId);

    /**
     * Counts students by level ID (placeholder for future implementation)
     * 
     * @param levelId Academic level ID
     * @return Count of students
     */
    @Query("SELECT 0 FROM AcademicLevel al WHERE al.id = :levelId")
    Long countStudentsByLevelId(@Param("levelId") UUID levelId);

    // ==========================================
    // CUSTOM FIELD SEARCH QUERIES
    // ==========================================

    /**
     * Searches academic levels by custom field value using JSON path
     * 
     * @param tenantId Tenant ID
     * @param jsonPath JSON path to the custom field (e.g., "$.periodo_academico")
     * @param value Value to search for
     * @param pageable Pagination parameters
     * @return Page of academic levels matching the custom field criteria
     */
    @Query("SELECT al FROM AcademicLevel al WHERE al.tenantId = :tenantId " +
           "AND al.isActive = true " +
           "AND JSON_EXTRACT(al.customFields, :jsonPath) = :value " +
           "ORDER BY al.levelOrder")
    Page<AcademicLevel> findByCustomField(@Param("tenantId") UUID tenantId, 
                                         @Param("jsonPath") String jsonPath, 
                                         @Param("value") String value, 
                                         Pageable pageable);

    /**
     * Searches academic levels by custom field value within a campus branch
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param jsonPath JSON path to the custom field (e.g., "$.periodo_academico")
     * @param value Value to search for
     * @param pageable Pagination parameters
     * @return Page of academic levels matching the custom field criteria
     */
    @Query("SELECT al FROM AcademicLevel al WHERE al.campusBranchId = :campusBranchId " +
           "AND al.tenantId = :tenantId " +
           "AND al.isActive = true " +
           "AND JSON_EXTRACT(al.customFields, :jsonPath) = :value " +
           "ORDER BY al.levelOrder")
    Page<AcademicLevel> findByCustomFieldAndCampusBranch(@Param("campusBranchId") UUID campusBranchId,
                                                        @Param("tenantId") UUID tenantId, 
                                                        @Param("jsonPath") String jsonPath, 
                                                        @Param("value") String value, 
                                                        Pageable pageable);

    // ==========================================
    // PERIODO ACADEMICO QUERIES
    // ==========================================

    /**
     * Finds academic levels by periodo academico
     * 
     * @param periodoAcademico Periodo academico to search for
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByPeriodoAcademicoAndTenantIdAndIsActiveTrue(String periodoAcademico, UUID tenantId, Pageable pageable);

    /**
     * Finds academic levels by periodo academico within a campus branch
     * 
     * @param periodoAcademico Periodo academico to search for
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByPeriodoAcademicoAndCampusBranchIdAndTenantIdAndIsActiveTrue(String periodoAcademico, UUID campusBranchId, UUID tenantId, Pageable pageable);
}
