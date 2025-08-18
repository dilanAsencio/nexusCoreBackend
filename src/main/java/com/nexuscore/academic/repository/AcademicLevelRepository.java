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
 * with support for multi-tenant isolation and campus-specific filtering.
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
     * Finds academic level by ID and campus within tenant scope
     * 
     * @param id Academic level ID
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @return Optional academic level
     */
    Optional<AcademicLevel> findByIdAndCampusIdAndTenantId(UUID id, UUID campusId, UUID tenantId);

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
    // CAMPUS-SCOPED QUERIES
    // ==========================================

    /**
     * Finds all active academic levels for a specific campus
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByCampusIdAndTenantIdAndIsActiveTrue(UUID campusId, UUID tenantId, Pageable pageable);

    /**
     * Finds all academic levels for a specific campus (including inactive)
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByCampusIdAndTenantId(UUID campusId, UUID tenantId, Pageable pageable);

    /**
     * Finds all active academic levels for a campus ordered by level order
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @return List of academic levels
     */
    List<AcademicLevel> findByCampusIdAndTenantIdAndIsActiveTrueOrderByLevelOrder(UUID campusId, UUID tenantId);

    // ==========================================
    // VALIDATION QUERIES
    // ==========================================

    /**
     * Checks if a code exists for a campus within tenant
     * 
     * @param code Academic level code
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @return true if code exists
     */
    boolean existsByCodeAndCampusIdAndTenantId(String code, UUID campusId, UUID tenantId);

    /**
     * Checks if a code exists for a campus within tenant excluding specific level
     * 
     * @param code Academic level code
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @param levelId Academic level ID to exclude
     * @return true if code exists for another level
     */
    boolean existsByCodeAndCampusIdAndTenantIdAndIdNot(String code, UUID campusId, UUID tenantId, UUID levelId);

    /**
     * Checks if a level order exists for a campus within tenant
     * 
     * @param levelOrder Level order number
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @return true if level order exists
     */
    boolean existsByLevelOrderAndCampusIdAndTenantId(Integer levelOrder, UUID campusId, UUID tenantId);

    /**
     * Checks if a level order exists for a campus within tenant excluding specific level
     * 
     * @param levelOrder Level order number
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @param levelId Academic level ID to exclude
     * @return true if level order exists for another level
     */
    boolean existsByLevelOrderAndCampusIdAndTenantIdAndIdNot(Integer levelOrder, UUID campusId, UUID tenantId, UUID levelId);

    // ==========================================
    // SEARCH AND FILTER QUERIES
    // ==========================================

    /**
     * Searches academic levels by name or code within campus and tenant
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @param search Search term for name or code
     * @param pageable Pagination parameters
     * @return Page of matching academic levels
     */
    @Query("SELECT al FROM AcademicLevel al WHERE al.campusId = :campusId AND al.tenantId = :tenantId " +
           "AND al.isActive = true AND (LOWER(al.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(al.code) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY al.levelOrder")
    Page<AcademicLevel> searchByCampusAndTenant(@Param("campusId") UUID campusId,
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
     * Counts active academic levels for a campus
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @return Count of active academic levels
     */
    Long countByCampusIdAndTenantIdAndIsActiveTrue(UUID campusId, UUID tenantId);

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
     * Finds the next available level order for a campus
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @return Next available level order
     */
    @Query("SELECT COALESCE(MAX(al.levelOrder), 0) + 1 FROM AcademicLevel al " +
           "WHERE al.campusId = :campusId AND al.tenantId = :tenantId")
    Integer findNextLevelOrder(@Param("campusId") UUID campusId, @Param("tenantId") UUID tenantId);

    /**
     * Finds academic levels by status within campus and tenant
     * 
     * @param campusId Campus ID
     * @param tenantId Tenant ID
     * @param status Status to filter by
     * @param pageable Pagination parameters
     * @return Page of academic levels
     */
    Page<AcademicLevel> findByCampusIdAndTenantIdAndStatus(UUID campusId, UUID tenantId, String status, Pageable pageable);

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
}
