package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.Campus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for the Campus entity.
 * Provides CRUD operations and specific queries for campus.
 */
@Repository
public interface CampusRepository extends JpaRepository<Campus, UUID>, JpaSpecificationExecutor<Campus> {

    /**
     * Finds all active campuses for a specific tenant.
     */
    List<Campus> findByTenantIdAndIsActiveTrue(UUID tenantId);

    /**
     * Finds all campuses for a specific tenant with pagination.
     */
    Page<Campus> findByTenantId(UUID tenantId, Pageable pageable);

    /**
     * Finds all active campuses for a specific tenant with pagination.
     */
    Page<Campus> findByTenantIdAndIsActiveTrue(UUID tenantId, Pageable pageable);

    /**
     * Finds a campus by tenant and code.
     */
    Optional<Campus> findByTenantIdAndCode(UUID tenantId, String code);

    /**
     * Finds a campus by ID and tenant (necessary for security validations).
     */
    Optional<Campus> findByIdAndTenantId(UUID id, UUID tenantId);

    /**
     * Finds campuses by tenant and name (case-insensitive).
     */
    List<Campus> findByTenantIdAndNameContainingIgnoreCase(UUID tenantId, String name);

    /**
     * Finds campuses by tenant and active status.
     */
    List<Campus> findByTenantIdAndIsActive(UUID tenantId, boolean isActive);

    /**
     * Finds campuses that contain a specific language in the PostgreSQL array.
     * NATIVE QUERY to handle the ANY operator on text[] arrays.
     */
    @Query(value = "SELECT * " +
                   "FROM campus c " +
                   "WHERE c.tenant_id = :tenantId " +
                   "AND c.is_active = true " +
                   "AND :language = ANY(c.languages)", 
           nativeQuery = true)
    List<Campus> findByTenantIdAndLanguagesContaining(
            @Param("tenantId") UUID tenantId, 
            @Param("language") String language);

    /**
     * Finds campuses by gender type.
     */
    List<Campus> findByTenantIdAndGenderAndIsActiveTrue(UUID tenantId, String gender);

    /**
     * Finds campuses by calendar type.
     */
    List<Campus> findByTenantIdAndCalendarTypeAndIsActiveTrue(UUID tenantId, String calendarType);

    /**
     * Finds campuses founded within a range of years.
     */
    @Query("SELECT c FROM Campus c " +
           "WHERE c.tenantId = :tenantId " +
           "AND c.isActive = true " +
           "AND c.foundationYear BETWEEN :startYear AND :endYear " +
           "ORDER BY c.foundationYear ASC")
    List<Campus> findByTenantIdAndFoundationYearBetween(
            @Param("tenantId") UUID tenantId,
            @Param("startYear") Integer startYear,
            @Param("endYear") Integer endYear);

    /**
     * Finds campuses with a minimum student capacity.
     */
    List<Campus> findByTenantIdAndMaxStudentsGreaterThanEqualAndIsActiveTrue(
            UUID tenantId, Integer minCapacity);

    /**
     * Finds campuses that have branches (branch_count > 0).
     */
    @Query("SELECT c FROM Campus c " +
           "WHERE c.tenantId = :tenantId " +
           "AND c.isActive = true " +
           "AND c.branchCount > 0 " +
           "ORDER BY c.branchCount DESC")
    List<Campus> findByTenantIdWithBranches(@Param("tenantId") UUID tenantId);

    /**
     * Finds top 5 campuses by student capacity.
     */
    List<Campus> findTop5ByTenantIdAndIsActiveTrueOrderByMaxStudentsDesc(UUID tenantId);

    /**
     * Counts the active campuses of a tenant.
     */
    @Query("SELECT COUNT(c) FROM Campus c " +
           "WHERE c.tenantId = :tenantId AND c.isActive = true")
    long countActiveCampusByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Counts campuses by tenant and active status.
     */
    long countByTenantIdAndIsActive(UUID tenantId, boolean isActive);

    /**
     * Sums the total student capacity of all active campuses of a tenant.
     */
    @Query("SELECT COALESCE(SUM(c.maxStudents), 0) FROM Campus c " +
           "WHERE c.tenantId = :tenantId AND c.isActive = true")
    long getTotalStudentCapacityByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Sums the maximum student capacity by tenant (alternative method).
     */
    @Query("SELECT COALESCE(SUM(c.maxStudents), 0) FROM Campus c " +
           "WHERE c.tenantId = :tenantId AND c.isActive = true")
    Long sumMaxStudentsByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Counts the total branches of all campuses of a tenant.
     */
    @Query("SELECT COALESCE(SUM(c.branchCount), 0) FROM Campus c " +
           "WHERE c.tenantId = :tenantId AND c.isActive = true")
    long getTotalBranchCountByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Finds campuses that have multiple languages (multilingual).
     * NATIVE QUERY to handle PostgreSQL array functions.
     */
    @Query(value = "SELECT * FROM campus c " +
                   "WHERE c.tenant_id = :tenantId " +
                   "AND c.is_active = true " +
                   "AND array_length(c.languages, 1) > 1", 
           nativeQuery = true)
    List<Campus> findMultilingualCampusByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Finds campuses by text in custom fields (JSONB).
     * NATIVE QUERY to leverage PostgreSQL JSONB functions.
     */
    @Query(value = "SELECT * FROM campus c " +
                   "WHERE c.tenant_id = :tenantId " +
                   "AND c.is_active = true " +
                   "AND c.custom_fields::text ILIKE CONCAT('%', :searchText, '%')", 
           nativeQuery = true)
    List<Campus> findByTenantIdAndCustomFieldsContaining(
            @Param("tenantId") UUID tenantId,
            @Param("searchText") String searchText);

    /**
     * Gets the unique languages of all campuses of a tenant.
     * NATIVE QUERY to use unnest() on arrays.
     */
    @Query(value = "SELECT DISTINCT unnest(c.languages) as language " +
                   "FROM campus c " +
                   "WHERE c.tenant_id = :tenantId " +
                   "AND c.is_active = true " +
                   "AND c.languages IS NOT NULL " +
                   "ORDER BY language", 
           nativeQuery = true)
    List<String> findDistinctLanguagesByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * General text search in name, description, mission, and vision.
     */
    @Query("SELECT c FROM Campus c " +
           "WHERE c.tenantId = :tenantId " +
           "AND c.isActive = true " +
           "AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
           "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
           "OR LOWER(c.mission) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
           "OR LOWER(c.vision) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<Campus> findByTenantIdAndTextSearch(
            @Param("tenantId") UUID tenantId,
            @Param("searchText") String searchText,
            Pageable pageable);

    /**
     * Checks if a campus with the given code exists in the tenant.
     */
    boolean existsByTenantIdAndCode(UUID tenantId, String code);

    /**
     * Checks if a campus with the given code exists in the tenant (alternative method).
     */
    boolean existsByCodeAndTenantId(String code, UUID tenantId);

    /**
     * Checks if a campus with the given code exists in the tenant, excluding a specific ID.
     * Useful for update validations.
     */
    @Query("SELECT COUNT(c) > 0 FROM Campus c " +
           "WHERE c.tenantId = :tenantId " +
           "AND c.code = :code " +
           "AND c.id != :excludeId")
    boolean existsByTenantIdAndCodeAndIdNot(
            @Param("tenantId") UUID tenantId,
            @Param("code") String code,
            @Param("excludeId") UUID excludeId);

    /**
     * Checks if a campus with the given code exists in the tenant, excluding a specific ID (alternative method).
     */
    @Query("SELECT COUNT(c) > 0 FROM Campus c " +
           "WHERE c.code = :code " +
           "AND c.tenantId = :tenantId " +
           "AND c.id != :excludeId")
    boolean existsByCodeAndTenantIdAndIdNot(
            @Param("code") String code,
            @Param("tenantId") UUID tenantId,
            @Param("excludeId") UUID excludeId);

    /**
     * Checks if a campus exists by ID, tenant, and is active.
     */
    boolean existsByIdAndTenantIdAndIsActiveTrue(UUID id, UUID tenantId);

    /**
     * Updates the branch count of a campus.
     */
    @Modifying
    @Query("UPDATE Campus c SET c.branchCount = :branchCount, c.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE c.id = :campusId")
    void updateBranchCount(@Param("campusId") UUID campusId, @Param("branchCount") Integer branchCount);
}