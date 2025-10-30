package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.CampusBranch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CampusBranchRepository extends JpaRepository<CampusBranch, UUID>, JpaSpecificationExecutor<CampusBranch> {

    /**
     * Finds a branch by ID and campus ID
     */
    Optional<CampusBranch> findByIdAndCampusId(UUID id, UUID campusId);

    /**
     * Finds all branches of a campus
     */
    List<CampusBranch> findByCampusId(UUID campusId);

    /**
     * Finds branches of a campus with a specific status
     */
    List<CampusBranch> findByCampusIdAndIsActive(UUID campusId, boolean isActive);

    /**
     * Finds branches of a campus with pagination
     */
    Page<CampusBranch> findByCampusId(UUID campusId, Pageable pageable);

    /**
     * Finds branches of a campus with a specific status and pagination
     */
    Page<CampusBranch> findByCampusIdAndIsActive(UUID campusId, boolean isActive, Pageable pageable);

    /*
     * UNIQUENESS VALIDATIONS
     */
    /**
     * Checks if a branch with the given name exists in the specific campus
     */
    boolean existsByNameAndCampusId(String name, UUID campusId);

    /**
     * Checks if an active branch exists by ID
     */
    boolean existsByIdAndIsActiveTrue(UUID id);

    /**
     * Checks if a branch with the given name exists in the campus, excluding a specific ID
     */
    boolean existsByNameAndCampusIdAndIdNot(String name, UUID campusId, UUID excludeId);

    /**
     * Finds a branch by name and campus ID
     */
    Optional<CampusBranch> findByNameAndCampusId(String name, UUID campusId);

    /*
     * COUNT QUERIES
     */
    /**
     * Counts branches by campus ID and active status
     */
    int countByCampusIdAndIsActive(UUID campusId, boolean isActive);

    /**
     * Counts total branches by campus ID
     */
    int countByCampusId(UUID campusId);

    /**
     * Counts branches by tenant (via join with campus)
     */
    @Query("SELECT COUNT(cb) FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId")
    long countByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Counts active branches by tenant
     */
    @Query("SELECT COUNT(cb) FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true")
    long countActiveByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Gets only the names of the branches of a campus
     */
    @Query("SELECT cb.name FROM CampusBranch cb WHERE cb.campusId = :campusId AND cb.isActive = true " +
           "ORDER BY cb.name")
    List<String> findBranchNamesByCampusId(@Param("campusId") UUID campusId);

    /**
     * Gets basic info of branches (ID and name) by campus
     */
    @Query("SELECT cb.id, cb.name FROM CampusBranch cb WHERE cb.campusId = :campusId AND cb.isActive = true " +
           "ORDER BY cb.name")
    List<Object[]> findBasicInfoByCampusId(@Param("campusId") UUID campusId);

    /**
     * Finds branches by city
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND UPPER(cb.city) = UPPER(:city)")
    List<CampusBranch> findByTenantIdAndCity(@Param("tenantId") UUID tenantId, @Param("city") String city);

    /**
     * Finds branches by department
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND UPPER(cb.department) = UPPER(:department)")
    List<CampusBranch> findByTenantIdAndDepartment(@Param("tenantId") UUID tenantId, @Param("department") String department);

    /**
     * Finds branches by city and department
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND UPPER(cb.city) = UPPER(:city) " +
           "AND UPPER(cb.department) = UPPER(:department)")
    List<CampusBranch> findByTenantIdAndCityAndDepartment(@Param("tenantId") UUID tenantId, 
                                                          @Param("city") String city, 
                                                          @Param("department") String department);

    /**
     * Finds branches that have green zones
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.hasGreenZones = true AND cb.isActive = true")
    List<CampusBranch> findByTenantIdAndHasGreenZones(@Param("tenantId") UUID tenantId);

    /**
     * Finds branches that have laboratory
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.hasLaboratory = true AND cb.isActive = true")
    List<CampusBranch> findByTenantIdAndHasLaboratory(@Param("tenantId") UUID tenantId);

    /**
     * Finds branches that have sports zones
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.hasSportsZones = true AND cb.isActive = true")
    List<CampusBranch> findByTenantIdAndHasSportsZones(@Param("tenantId") UUID tenantId);

    /**
     * Finds branches by multiple features
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true " +
           "AND (:hasGreenZones IS NULL OR cb.hasGreenZones = :hasGreenZones) " +
           "AND (:hasLaboratory IS NULL OR cb.hasLaboratory = :hasLaboratory) " +
           "AND (:hasSportsZones IS NULL OR cb.hasSportsZones = :hasSportsZones)")
    List<CampusBranch> findByTenantIdAndFeatures(@Param("tenantId") UUID tenantId,
                                                 @Param("hasGreenZones") Boolean hasGreenZones,
                                                 @Param("hasLaboratory") Boolean hasLaboratory,
                                                 @Param("hasSportsZones") Boolean hasSportsZones);

    /**
     * Search by text in multiple fields including campus
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId " +
           "AND (UPPER(cb.name) LIKE UPPER(CONCAT('%', :searchText, '%')) " +
           "OR UPPER(cb.city) LIKE UPPER(CONCAT('%', :searchText, '%')) " +
           "OR UPPER(cb.department) LIKE UPPER(CONCAT('%', :searchText, '%')) " +
           "OR UPPER(cb.neighborhood) LIKE UPPER(CONCAT('%', :searchText, '%')) " +
           "OR UPPER(c.name) LIKE UPPER(CONCAT('%', :searchText, '%')))")
    Page<CampusBranch> searchByTextWithCampus(@Param("tenantId") UUID tenantId, 
                                             @Param("searchText") String searchText, 
                                             Pageable pageable);

    /**
     * Search with multiple filters
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId " +
           "AND (:campusId IS NULL OR cb.campusId = :campusId) " +
           "AND (:isActive IS NULL OR cb.isActive = :isActive) " +
           "AND (:city IS NULL OR UPPER(cb.city) LIKE UPPER(CONCAT('%', :city, '%'))) " +
           "AND (:department IS NULL OR UPPER(cb.department) LIKE UPPER(CONCAT('%', :department, '%')))")
    Page<CampusBranch> findWithFilters(@Param("tenantId") UUID tenantId,
                                      @Param("campusId") UUID campusId,
                                      @Param("isActive") Boolean isActive,
                                      @Param("city") String city,
                                      @Param("department") String department,
                                      Pageable pageable);

    /**
     * Gets branches with campus information
     */
    @Query("SELECT cb, c FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true " +
           "ORDER BY c.name, cb.name")
    List<Object[]> findBranchesWithCampusInfo(@Param("tenantId") UUID tenantId);

    /**
     * Gets branches with campus information paged
     */
    @Query("SELECT cb, c FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId " +
           "ORDER BY c.name, cb.name")
    Page<Object[]> findBranchesWithCampusInfoPaged(@Param("tenantId") UUID tenantId, Pageable pageable);

    /**
     * Updates the active status of a branch
     */
    @Modifying
    @Query("UPDATE CampusBranch cb SET cb.isActive = :isActive, cb.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE cb.id = :branchId")
    void updateActiveStatus(@Param("branchId") UUID branchId, @Param("isActive") Boolean isActive);

    /**
     * Updates the photos of a branch
     */
    @Modifying
    @Query("UPDATE CampusBranch cb SET cb.photos = :photos, cb.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE cb.id = :branchId")
    void updatePhotos(@Param("branchId") UUID branchId, @Param("photos") List<String> photos);

    /**
     * Gets statistics grouped by city
     */
    @Query("SELECT cb.city, COUNT(cb) FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true " +
           "GROUP BY cb.city ORDER BY COUNT(cb) DESC")
    List<Object[]> getCityStatistics(@Param("tenantId") UUID tenantId);

    /**
     * Gets statistics grouped by department
     */
    @Query("SELECT cb.department, COUNT(cb) FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true " +
           "GROUP BY cb.department ORDER BY COUNT(cb) DESC")
    List<Object[]> getDepartmentStatistics(@Param("tenantId") UUID tenantId);

    /**
     * Gets feature statistics
     */
    @Query("SELECT " +
           "SUM(CASE WHEN cb.hasGreenZones = true THEN 1 ELSE 0 END) as greenZones, " +
           "SUM(CASE WHEN cb.hasLaboratory = true THEN 1 ELSE 0 END) as laboratory, " +
           "SUM(CASE WHEN cb.hasSportsZones = true THEN 1 ELSE 0 END) as sportsZones " +
           "FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true")
    Object[] getFeatureStatistics(@Param("tenantId") UUID tenantId);

    /**
     * Gets campuses with the most branches
     */
    @Query("SELECT c.name, COUNT(cb) as branchCount FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true " +
           "GROUP BY c.id, c.name ORDER BY COUNT(cb) DESC")
    List<Object[]> getCampusWithMostBranches(@Param("tenantId") UUID tenantId, Pageable pageable);

    /**
     * Checks if a branch has assigned assets (prepared for future integration)
     */
    @Query("SELECT COUNT(1) > 0 FROM CampusBranch cb WHERE cb.id = :branchId")
    boolean hasAssets(@Param("branchId") UUID branchId);

    /**
     * Checks if a branch has access logs (prepared for future integration)
     */
    @Query("SELECT COUNT(1) > 0 FROM CampusBranch cb WHERE cb.id = :branchId")
    boolean hasAccessLogs(@Param("branchId") UUID branchId);

    /**
     * Finds branches by proximity using coordinates (prepared for future implementation)
     */
    @Query(value = "SELECT cb.* FROM campus_branch cb " +
                   "JOIN campus c ON cb.campus_id = c.id " +
                   "WHERE c.tenant_id = :tenantId AND cb.is_active = true " +
                   "ORDER BY cb.created_at DESC " +
                   "LIMIT :limit",
           nativeQuery = true)
    List<CampusBranch> findMostRecent(@Param("tenantId") UUID tenantId, @Param("limit") int limit);

    /**
     * Gets branches with complete formatted addresses
     */
    @Query(value = "SELECT cb.*, " +
                   "CONCAT_WS(' ', " +
                   "  cb.street_type, " +
                   "  cb.street_name, " +
                   "  CASE WHEN cb.number_primary IS NOT NULL THEN CONCAT('#', cb.number_primary) END, " +
                   "  cb.complement_primary, " +
                   "  CASE WHEN cb.number_secondary IS NOT NULL THEN CONCAT('-', cb.number_secondary) END, " +
                   "  cb.complement_secondary " +
                   ") as formatted_address " +
                   "FROM campus_branch cb " +
                   "JOIN campus c ON cb.campus_id = c.id " +
                   "WHERE c.tenant_id = :tenantId",
           nativeQuery = true)
    List<Object[]> findBranchesWithFormattedAddress(@Param("tenantId") UUID tenantId);

    /**
     * Gets complete statistical summary of branches
     */
    @Query(value = "SELECT " +
                   "COUNT(*) as total_branches, " +
                   "COUNT(CASE WHEN is_active = true THEN 1 END) as active_branches, " +
                   "COUNT(CASE WHEN has_green_zones = true THEN 1 END) as with_green_zones, " +
                   "COUNT(CASE WHEN has_laboratory = true THEN 1 END) as with_laboratory, " +
                   "COUNT(CASE WHEN has_sports_zones = true THEN 1 END) as with_sports_zones, " +
                   "COUNT(DISTINCT city) as unique_cities, " +
                   "COUNT(DISTINCT department) as unique_departments " +
                   "FROM campus_branch cb " +
                   "JOIN campus c ON cb.campus_id = c.id " +
                   "WHERE c.tenant_id = :tenantId",
           nativeQuery = true)
    Object[] getBranchStatisticsSummary(@Param("tenantId") UUID tenantId);

    /**
     * Checks if there is at least one active branch for the tenant
     */
    @Query("SELECT COUNT(cb) > 0 FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.isActive = true")
    boolean existsActiveByTenantId(@Param("tenantId") UUID tenantId);

    /**
     * Finds branches by creation date range
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId AND cb.createdAt BETWEEN :startDate AND :endDate")
    List<CampusBranch> findByTenantIdAndCreatedAtBetween(@Param("tenantId") UUID tenantId, 
                                                        @Param("startDate") java.time.LocalDateTime startDate, 
                                                        @Param("endDate") java.time.LocalDateTime endDate);

    /**
     * Finds branches with custom sorting
     */
    @Query("SELECT cb FROM CampusBranch cb JOIN Campus c ON cb.campusId = c.id " +
           "WHERE c.tenantId = :tenantId " +
           "ORDER BY " +
           "CASE WHEN :sortBy = 'name' THEN cb.name END ASC, " +
           "CASE WHEN :sortBy = 'city' THEN cb.city END ASC, " +
           "CASE WHEN :sortBy = 'campus' THEN c.name END ASC, " +
           "CASE WHEN :sortBy = 'created' THEN cb.createdAt END DESC")
    Page<CampusBranch> findAllWithCustomSort(@Param("tenantId") UUID tenantId, 
                                            @Param("sortBy") String sortBy, 
                                            Pageable pageable);
}