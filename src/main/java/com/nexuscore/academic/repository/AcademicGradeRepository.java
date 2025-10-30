package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.AcademicGrade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.math.BigDecimal;

/**
 * Repository for academic grade management
 * 
 * Provides CRUD operations and specialized queries for academic grades,
 * with support for multi-tenant isolation and academic level-specific filtering.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface AcademicGradeRepository extends JpaRepository<AcademicGrade, UUID> {

    // ==========================================
    // BASIC CRUD QUERIES
    // ==========================================

    /**
     * Finds academic grade by ID within tenant scope
     * 
     * @param id Academic grade ID
     * @param tenantId Tenant ID
     * @return Optional academic grade
     */
    Optional<AcademicGrade> findByIdAndTenantId(UUID id, UUID tenantId);

    /**
     * Finds academic grade by ID and academic level within tenant scope
     * 
     * @param id Academic grade ID
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return Optional academic grade
     */
    Optional<AcademicGrade> findByIdAndAcademicLevelIdAndTenantId(UUID id, UUID academicLevelId, UUID tenantId);

    // ==========================================
    // TENANT-SCOPED QUERIES
    // ==========================================

    /**
     * Finds all active academic grades for a tenant
     * 
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    Page<AcademicGrade> findByTenantIdAndIsActiveTrue(UUID tenantId, Pageable pageable);

    /**
     * Finds all academic grades for a tenant (including inactive)
     * 
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    Page<AcademicGrade> findByTenantId(UUID tenantId, Pageable pageable);

    /**
     * Finds all active academic grades for a tenant as a list
     * 
     * @param tenantId Tenant ID
     * @return List of academic grades
     */
    List<AcademicGrade> findByTenantIdAndIsActiveTrueOrderByGradeOrder(UUID tenantId);

    // ==========================================
    // ACADEMIC LEVEL-SCOPED QUERIES
    // ==========================================

    /**
     * Finds all active academic grades for a specific academic level
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    Page<AcademicGrade> findByAcademicLevelIdAndTenantIdAndIsActiveTrue(UUID academicLevelId, UUID tenantId, Pageable pageable);

    /**
     * Finds all academic grades for a specific academic level (including inactive)
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    Page<AcademicGrade> findByAcademicLevelIdAndTenantId(UUID academicLevelId, UUID tenantId, Pageable pageable);

    /**
     * Finds all active academic grades for an academic level ordered by grade order
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return List of academic grades
     */
    List<AcademicGrade> findByAcademicLevelIdAndTenantIdAndIsActiveTrueOrderByGradeOrder(UUID academicLevelId, UUID tenantId);

    // ==========================================
    // VALIDATION QUERIES
    // ==========================================

    /**
     * Checks if a code exists for an academic level within tenant
     * 
     * @param code Academic grade code
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return true if code exists
     */
    boolean existsByCodeAndAcademicLevelIdAndTenantId(String code, UUID academicLevelId, UUID tenantId);

    /**
     * Checks if a code exists for an academic level within tenant excluding specific grade
     * 
     * @param code Academic grade code
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param gradeId Academic grade ID to exclude
     * @return true if code exists for another grade
     */
    boolean existsByCodeAndAcademicLevelIdAndTenantIdAndIdNot(String code, UUID academicLevelId, UUID tenantId, UUID gradeId);

    /**
     * Checks if a grade order exists for an academic level within tenant
     * 
     * @param gradeOrder Grade order number
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return true if grade order exists
     */
    boolean existsByGradeOrderAndAcademicLevelIdAndTenantId(Integer gradeOrder, UUID academicLevelId, UUID tenantId);

    /**
     * Checks if a grade order exists for an academic level within tenant excluding specific grade
     * 
     * @param gradeOrder Grade order number
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param gradeId Academic grade ID to exclude
     * @return true if grade order exists for another grade
     */
    boolean existsByGradeOrderAndAcademicLevelIdAndTenantIdAndIdNot(Integer gradeOrder, UUID academicLevelId, UUID tenantId, UUID gradeId);

    // ==========================================
    // SEARCH AND FILTER QUERIES
    // ==========================================

    /**
     * Searches academic grades by name or code within academic level and tenant
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param search Search term for name or code
     * @param pageable Pagination parameters
     * @return Page of matching academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.academicLevelId = :academicLevelId AND ag.tenantId = :tenantId " +
           "AND ag.isActive = true AND (LOWER(ag.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(ag.code) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY ag.gradeOrder")
    Page<AcademicGrade> searchByAcademicLevelAndTenant(@Param("academicLevelId") UUID academicLevelId,
                                                       @Param("tenantId") UUID tenantId,
                                                       @Param("search") String search,
                                                       Pageable pageable);

    /**
     * Searches academic grades by name or code within tenant
     * 
     * @param tenantId Tenant ID
     * @param search Search term for name or code
     * @param pageable Pagination parameters
     * @return Page of matching academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId " +
           "AND ag.isActive = true AND (LOWER(ag.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(ag.code) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY ag.gradeOrder")
    Page<AcademicGrade> searchByTenant(@Param("tenantId") UUID tenantId,
                                      @Param("search") String search,
                                      Pageable pageable);

    // ==========================================
    // ENROLLMENT QUERIES
    // ==========================================

    /**
     * Finds academic grades with available capacity
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return List of academic grades with available capacity
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.academicLevelId = :academicLevelId AND ag.tenantId = :tenantId " +
           "AND ag.isActive = true AND ag.enrollmentOpen = true AND ag.currentEnrollment < ag.maxCapacity " +
           "ORDER BY ag.gradeOrder")
    List<AcademicGrade> findAvailableGradesByAcademicLevel(@Param("academicLevelId") UUID academicLevelId,
                                                           @Param("tenantId") UUID tenantId);

    /**
     * Finds academic grades that are full
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return List of full academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.academicLevelId = :academicLevelId AND ag.tenantId = :tenantId " +
           "AND ag.isActive = true AND ag.currentEnrollment >= ag.maxCapacity " +
           "ORDER BY ag.gradeOrder")
    List<AcademicGrade> findFullGradesByAcademicLevel(@Param("academicLevelId") UUID academicLevelId,
                                                      @Param("tenantId") UUID tenantId);

    // ==========================================
    // STATISTICS QUERIES
    // ==========================================

    /**
     * Counts active academic grades for an academic level
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return Count of active academic grades
     */
    Long countByAcademicLevelIdAndTenantIdAndIsActiveTrue(UUID academicLevelId, UUID tenantId);

    /**
     * Counts active academic grades for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of active academic grades
     */
    Long countByTenantIdAndIsActiveTrue(UUID tenantId);

    /**
     * Counts active academic grades for a campus branch via academic level
     * 
     * @param campusBranchId Campus branch ID
     * @param tenantId Tenant ID  
     * @return Count of active academic grades
     */
    @Query("SELECT COUNT(ag) FROM AcademicGrade ag " +
           "JOIN AcademicLevel al ON ag.academicLevelId = al.id " +
           "WHERE al.campusBranchId = :campusBranchId " +
           "AND ag.tenantId = :tenantId AND ag.isActive = true")
    Long countByCampusBranchIdAndTenantId(@Param("campusBranchId") UUID campusBranchId, 
                                         @Param("tenantId") UUID tenantId);

    /**
     * Counts academic grades with enrollment open
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return Count of academic grades with enrollment open
     */
    Long countByAcademicLevelIdAndTenantIdAndEnrollmentOpenTrue(UUID academicLevelId, UUID tenantId);

    // ==========================================
    // ORDERING QUERIES
    // ==========================================

    /**
     * Finds the next available grade order for an academic level
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @return Next available grade order
     */
    @Query("SELECT COALESCE(MAX(ag.gradeOrder), 0) + 1 FROM AcademicGrade ag " +
           "WHERE ag.academicLevelId = :academicLevelId AND ag.tenantId = :tenantId")
    Integer findNextGradeOrder(@Param("academicLevelId") UUID academicLevelId, @Param("tenantId") UUID tenantId);

    /**
     * Finds academic grades by status within academic level and tenant
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param status Status to filter by
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    Page<AcademicGrade> findByAcademicLevelIdAndTenantIdAndStatus(UUID academicLevelId, UUID tenantId, String status, Pageable pageable);

    // ==========================================
    // ADDITIONAL QUERIES FOR UPDATE/DELETE OPERATIONS
    // ==========================================

    /**
     * Counts all academic grades for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of all academic grades
     */
    Long countByTenantId(UUID tenantId);

    /**
     * Checks if a code exists for a tenant excluding specific grade
     * 
     * @param code Academic grade code
     * @param tenantId Tenant ID
     * @param gradeId Academic grade ID to exclude
     * @return true if code exists for another grade
     */
    boolean existsByCodeAndTenantIdAndIdNot(String code, UUID tenantId, UUID gradeId);

    /**
     * Checks if a grade order exists for a tenant excluding specific grade
     * 
     * @param gradeOrder Grade order number
     * @param tenantId Tenant ID
     * @param gradeId Academic grade ID to exclude
     * @return true if grade order exists for another grade
     */
    boolean existsByGradeOrderAndTenantIdAndIdNot(Integer gradeOrder, UUID tenantId, UUID gradeId);

    /**
     * Finds grade order distribution for a tenant
     * 
     * @param tenantId Tenant ID
     * @return List of grade order and count pairs
     */
    @Query("SELECT ag.gradeOrder, COUNT(ag) FROM AcademicGrade ag WHERE ag.tenantId = :tenantId GROUP BY ag.gradeOrder ORDER BY ag.gradeOrder")
    List<Object[]> findGradeOrderDistributionByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Finds top academic grades for a tenant
     * 
     * @param tenantId Tenant ID
     * @param limit Maximum number of results
     * @return List of academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true ORDER BY ag.gradeOrder LIMIT :limit")
    List<AcademicGrade> findTopGradesByTenantId(@Param("tenantId") UUID tenantId, @Param("limit") int limit);

    /**
     * Counts academic grades created after a specific date
     * 
     * @param tenantId Tenant ID
     * @param date Date to check from
     * @return Count of academic grades
     */
    Long countByTenantIdAndCreatedAtAfter(UUID tenantId, LocalDateTime date);

    /**
     * Counts academic grades updated after a specific date
     * 
     * @param tenantId Tenant ID
     * @param date Date to check from
     * @return Count of academic grades
     */
    Long countByTenantIdAndUpdatedAtAfter(UUID tenantId, LocalDateTime date);

    /**
     * Counts students by grade ID (placeholder for future implementation)
     * 
     * @param gradeId Academic grade ID
     * @return Count of students
     */
    @Query("SELECT 0 FROM AcademicGrade ag WHERE ag.id = :gradeId")
    Long countStudentsByGradeId(@Param("gradeId") UUID gradeId);

    // ==========================================
    // STATISTICS QUERIES
    // ==========================================

    /**
     * Sums max capacity for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Sum of max capacity
     */
    @Query("SELECT COALESCE(SUM(ag.maxCapacity), 0) FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true")
    Long sumMaxCapacityByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Sums current enrollment for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Sum of current enrollment
     */
    @Query("SELECT COALESCE(SUM(ag.currentEnrollment), 0) FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true")
    Long sumCurrentEnrollmentByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Counts full grades for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of full grades
     */
    @Query("SELECT COUNT(ag) FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true AND ag.currentEnrollment >= ag.maxCapacity")
    Long countFullGradesByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Counts grades with available capacity for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of grades with available capacity
     */
    @Query("SELECT COUNT(ag) FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true AND ag.currentEnrollment < ag.maxCapacity")
    Long countGradesWithAvailableCapacityByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Counts grades with enrollment open for a tenant
     * 
     * @param tenantId Tenant ID
     * @return Count of grades with enrollment open
     */
    @Query("SELECT COUNT(ag) FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true AND ag.enrollmentOpen = true")
    Long countGradesWithEnrollmentOpenByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Finds top grades by enrollment for a tenant
     * 
     * @param tenantId Tenant ID
     * @param limit Maximum number of results
     * @return List of top grades by enrollment
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId AND ag.isActive = true ORDER BY ag.currentEnrollment DESC LIMIT :limit")
    List<AcademicGrade> findTopGradesByEnrollmentByTenantId(@Param("tenantId") UUID tenantId, @Param("limit") int limit);

    // ==========================================
    // CUSTOM FIELD SEARCH QUERIES
    // ==========================================

    /**
     * Searches academic grades by custom field value using JSON path
     * 
     * @param tenantId Tenant ID
     * @param jsonPath JSON path to the custom field (e.g., "$.periodo_academico")
     * @param value Value to search for
     * @param pageable Pagination parameters
     * @return Page of academic grades matching the custom field criteria
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId " +
           "AND ag.isActive = true " +
           "AND JSON_EXTRACT(ag.customFields, :jsonPath) = :value " +
           "ORDER BY ag.gradeOrder")
    Page<AcademicGrade> findByCustomField(@Param("tenantId") UUID tenantId, 
                                         @Param("jsonPath") String jsonPath, 
                                         @Param("value") String value, 
                                         Pageable pageable);

    /**
     * Searches academic grades by custom field value within an academic level
     * 
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param jsonPath JSON path to the custom field (e.g., "$.periodo_academico")
     * @param value Value to search for
     * @param pageable Pagination parameters
     * @return Page of academic grades matching the custom field criteria
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.academicLevelId = :academicLevelId " +
           "AND ag.tenantId = :tenantId " +
           "AND ag.isActive = true " +
           "AND JSON_EXTRACT(ag.customFields, :jsonPath) = :value " +
           "ORDER BY ag.gradeOrder")
    Page<AcademicGrade> findByCustomFieldAndLevel(@Param("academicLevelId") UUID academicLevelId,
                                                 @Param("tenantId") UUID tenantId, 
                                                 @Param("jsonPath") String jsonPath, 
                                                 @Param("value") String value, 
                                                 Pageable pageable);

    // ==========================================
    // VALOR-SPECIFIC QUERIES
    // ==========================================

    /**
     * Finds academic grades by price range
     * 
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId " +
           "AND ag.isActive = true " +
           "AND ag.valor >= :minPrice AND ag.valor <= :maxPrice " +
           "ORDER BY ag.valor")
    Page<AcademicGrade> findByPriceRange(@Param("minPrice") BigDecimal minPrice,
                                       @Param("maxPrice") BigDecimal maxPrice,
                                       @Param("tenantId") UUID tenantId, 
                                       Pageable pageable);

    /**
     * Finds academic grades by price range within an academic level
     * 
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @param academicLevelId Academic level ID
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.academicLevelId = :academicLevelId " +
           "AND ag.tenantId = :tenantId " +
           "AND ag.isActive = true " +
           "AND ag.valor >= :minPrice AND ag.valor <= :maxPrice " +
           "ORDER BY ag.valor")
    Page<AcademicGrade> findByPriceRangeAndLevel(@Param("minPrice") BigDecimal minPrice,
                                               @Param("maxPrice") BigDecimal maxPrice,
                                               @Param("academicLevelId") UUID academicLevelId,
                                               @Param("tenantId") UUID tenantId, 
                                               Pageable pageable);

    /**
     * Finds academic grades with prices above a certain amount
     * 
     * @param minPrice Minimum price
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId " +
           "AND ag.isActive = true " +
           "AND ag.valor >= :minPrice " +
           "ORDER BY ag.valor")
    Page<AcademicGrade> findByMinPrice(@Param("minPrice") BigDecimal minPrice,
                                     @Param("tenantId") UUID tenantId, 
                                     Pageable pageable);

    /**
     * Finds academic grades with prices below a certain amount
     * 
     * @param maxPrice Maximum price
     * @param tenantId Tenant ID
     * @param pageable Pagination parameters
     * @return Page of academic grades
     */
    @Query("SELECT ag FROM AcademicGrade ag WHERE ag.tenantId = :tenantId " +
           "AND ag.isActive = true " +
           "AND ag.valor <= :maxPrice " +
           "ORDER BY ag.valor")
    Page<AcademicGrade> findByMaxPrice(@Param("maxPrice") BigDecimal maxPrice,
                                     @Param("tenantId") UUID tenantId, 
                                     Pageable pageable);

    List<AcademicGrade> findByAcademicLevelIdInAndTenantIdAndIsActiveTrueOrderByGradeOrder(Collection<UUID> academicLevelIds, UUID tenantId);
}
