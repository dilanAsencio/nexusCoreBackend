package com.nexuscore.publiccontent.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for querying PublicTenantSearch materialized view.
 * 
 * READ-ONLY repository for optimized tenant search operations.
 * Materialized view combines tenants + tenant_configs data.
 * Refreshed automatically every hour via database job.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface PublicTenantSearchRepository extends JpaRepository<PublicTenantSearch, UUID>,
              JpaSpecificationExecutor<PublicTenantSearch> {

       /*
        * BASIC LISTING QUERIES
        */

       /**
        * Find all active and publicly visible tenants
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findAllPublicTenants(Pageable pageable);

       /**
        * Find all featured tenants
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true AND pts.isFeatured = true " +
                     "ORDER BY pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findAllFeaturedTenants(Pageable pageable);

       /**
        * Find featured tenants without pagination (for homepage carousel)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true AND pts.isFeatured = true " +
                     "ORDER BY pts.featuredOrder ASC, pts.searchName ASC")
       List<PublicTenantSearch> findFeaturedTenantsList();

       /**
        * Find random selection of tenants (for variety in listings)
        */
       @Query(value = "SELECT * FROM public.public_tenants_search pts " +
                     "WHERE pts.is_active = true AND pts.is_public_visible = true " +
                     "ORDER BY RANDOM() " +
                     "LIMIT :limit", nativeQuery = true)
       List<PublicTenantSearch> findRandomTenants(@Param("limit") int limit);

       /**
        * Find recently updated tenants
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.lastUpdated >= :sinceDate " +
                     "ORDER BY pts.lastUpdated DESC")
       List<PublicTenantSearch> findRecentlyUpdatedTenants(@Param("sinceDate") LocalDateTime sinceDate);

       /*
        * IDENTIFIER QUERIES
        */

       /**
        * Find tenant by subdomain (for direct access)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.subdomain = :subdomain " +
                     "AND pts.isActive = true AND pts.isPublicVisible = true")
       Optional<PublicTenantSearch> findBySubdomainAndPublic(@Param("subdomain") String subdomain);

       /**
        * Find tenant by ID (public access only)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.id = :tenantId " +
                     "AND pts.isActive = true AND pts.isPublicVisible = true")
       Optional<PublicTenantSearch> findByIdAndPublic(@Param("tenantId") UUID tenantId);

       /**
        * Check if tenant exists and is publicly visible
        */
       @Query("SELECT COUNT(pts) > 0 FROM PublicTenantSearch pts " +
                     "WHERE pts.subdomain = :subdomain " +
                     "AND pts.isActive = true AND pts.isPublicVisible = true")
       boolean existsBySubdomainAndPublic(@Param("subdomain") String subdomain);

       /**
        * Find tenant by any identifier (subdomain or name)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE (pts.subdomain = :identifier OR LOWER(pts.searchName) = LOWER(:identifier)) " +
                     "AND pts.isActive = true AND pts.isPublicVisible = true")
       Optional<PublicTenantSearch> findByIdentifierAndPublic(@Param("identifier") String identifier);

       /*
        * FULL-TEXT SEARCH QUERIES
        */

       /**
        * Search tenants by query (name, description, city, department)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (LOWER(pts.searchText) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  CASE WHEN LOWER(pts.searchName) LIKE LOWER(CONCAT('%', :query, '%')) THEN 1 ELSE 2 END, " +
                     "  pts.featuredOrder ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> searchTenants(@Param("query") String query, Pageable pageable);

       /**
        * Search tenants with relevance scoring
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (LOWER(pts.searchName) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "     OR LOWER(pts.publicDescription) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "     OR LOWER(pts.city) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "     OR LOWER(pts.department) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  CASE WHEN LOWER(pts.searchName) = LOWER(:query) THEN 1 " +
                     "       WHEN LOWER(pts.searchName) LIKE LOWER(CONCAT(:query, '%')) THEN 2 " +
                     "       WHEN LOWER(pts.searchName) LIKE LOWER(CONCAT('%', :query, '%')) THEN 3 " +
                     "       WHEN LOWER(pts.city) LIKE LOWER(CONCAT('%', :query, '%')) THEN 4 " +
                     "       ELSE 5 END, " +
                     "  pts.featuredOrder ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> searchTenantsWithRelevance(@Param("query") String query, Pageable pageable);

       /**
        * Search tenants by name only
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.searchName) LIKE LOWER(CONCAT('%', :name, '%')) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  LENGTH(pts.searchName) ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> searchTenantsByName(@Param("name") String name, Pageable pageable);

       /**
        * Search tenants in description
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.publicDescription) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> searchTenantsInDescription(@Param("query") String query, Pageable pageable);

       /**
        * Search suggestions (autocomplete)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.searchName) LIKE LOWER(CONCAT(:query, '%')) " +
                     "ORDER BY pts.isFeatured DESC, LENGTH(pts.searchName) ASC, pts.searchName ASC")
       List<PublicTenantSearch> findSearchSuggestions(@Param("query") String query, Pageable pageable);

       /*
        * GEOGRAPHIC LOCATION QUERIES
        */

       /**
        * Find tenants by city
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.city) = LOWER(:city) " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsByCity(@Param("city") String city, Pageable pageable);

       /**
        * Find tenants by department/state
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.department) = LOWER(:department) " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsByDepartment(@Param("department") String department, Pageable pageable);

       /**
        * Find tenants by city and department
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.city) = LOWER(:city) " +
                     "AND LOWER(pts.department) = LOWER(:department) " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsByCityAndDepartment(
                     @Param("city") String city,
                     @Param("department") String department,
                     Pageable pageable);

       /**
        * Find tenants near a specific location (contains search)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (LOWER(pts.city) LIKE LOWER(CONCAT('%', :location, '%')) " +
                     "     OR LOWER(pts.department) LIKE LOWER(CONCAT('%', :location, '%')) " +
                     "     OR LOWER(pts.addressSummary) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  CASE WHEN LOWER(pts.city) = LOWER(:location) THEN 1 " +
                     "       WHEN LOWER(pts.department) = LOWER(:location) THEN 2 " +
                     "       ELSE 3 END, " +
                     "  pts.featuredOrder ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsNearLocation(@Param("location") String location, Pageable pageable);

       /**
        * Get unique cities with tenant count
        */
       @Query("SELECT pts.city, COUNT(pts) as tenantCount " +
                     "FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.city IS NOT NULL " +
                     "GROUP BY pts.city " +
                     "ORDER BY tenantCount DESC, pts.city ASC")
       List<Object[]> findCitiesWithTenantCount();

       /**
        * Get unique departments with tenant count
        */
       @Query("SELECT pts.department, COUNT(pts) as tenantCount " +
                     "FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.department IS NOT NULL " +
                     "GROUP BY pts.department " +
                     "ORDER BY tenantCount DESC, pts.department ASC")
       List<Object[]> findDepartmentsWithTenantCount();

       /**
        * Get location hierarchy (department -> cities)
        */
       @Query("SELECT pts.department, pts.city, COUNT(pts) as tenantCount " +
                     "FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.department IS NOT NULL AND pts.city IS NOT NULL " +
                     "GROUP BY pts.department, pts.city " +
                     "ORDER BY pts.department ASC, tenantCount DESC, pts.city ASC")
       List<Object[]> getLocationHierarchy();

       /*
        * PLAN AND STATUS QUERIES
        */

       /**
        * Find tenants by plan type
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.planType = :planType " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsByPlan(@Param("planType") String planType, Pageable pageable);

       /**
        * Find premium tenants (Gold plan)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.planType = 'Oro' " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findPremiumTenants(Pageable pageable);

       /**
        * Get plan distribution statistics
        */
       @Query("SELECT pts.planType, COUNT(pts) as tenantCount " +
                     "FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.planType IS NOT NULL " +
                     "GROUP BY pts.planType " +
                     "ORDER BY tenantCount DESC")
       List<Object[]> getPlanDistribution();

       /**
        * Find tenants with complete information
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.publicDescription IS NOT NULL " +
                     "AND pts.logoUrl IS NOT NULL " +
                     "AND pts.contactEmail IS NOT NULL " +
                     "AND pts.city IS NOT NULL " +
                     "ORDER BY pts.isFeatured DESC, pts.featuredOrder ASC, pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsWithCompleteInfo(Pageable pageable);

       /**
        * Find tenants missing key information
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (pts.publicDescription IS NULL " +
                     "     OR pts.logoUrl IS NULL " +
                     "     OR pts.contactEmail IS NULL " +
                     "     OR pts.city IS NULL) " +
                     "ORDER BY pts.lastUpdated DESC")
       List<PublicTenantSearch> findTenantsWithIncompleteInfo();

       /*
        * COMBINED FILTER QUERIES
        */

       /**
        * Advanced search with multiple filters
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (:query IS NULL OR LOWER(pts.searchText) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "AND (:city IS NULL OR LOWER(pts.city) = LOWER(:city)) " +
                     "AND (:department IS NULL OR LOWER(pts.department) = LOWER(:department)) " +
                     "AND (:onlyFeatured IS NULL OR :onlyFeatured = false OR pts.isFeatured = true) " +
                     "AND (:planType IS NULL OR pts.planType = :planType) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  CASE WHEN :query IS NOT NULL AND LOWER(pts.searchName) LIKE LOWER(CONCAT('%', :query, '%')) THEN 1 ELSE 2 END, "
                     +
                     "  pts.featuredOrder ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsWithFilters(
                     @Param("query") String query,
                     @Param("city") String city,
                     @Param("department") String department,
                     @Param("onlyFeatured") Boolean onlyFeatured,
                     @Param("planType") String planType,
                     Pageable pageable);

       /**
        * Search with location preference (city first, then department)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (:query IS NULL OR LOWER(pts.searchText) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "AND (:preferredLocation IS NULL " +
                     "     OR LOWER(pts.city) LIKE LOWER(CONCAT('%', :preferredLocation, '%')) " +
                     "     OR LOWER(pts.department) LIKE LOWER(CONCAT('%', :preferredLocation, '%'))) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  CASE WHEN :preferredLocation IS NOT NULL AND LOWER(pts.city) LIKE LOWER(CONCAT('%', :preferredLocation, '%')) THEN 1 "
                     +
                     "       WHEN :preferredLocation IS NOT NULL AND LOWER(pts.department) LIKE LOWER(CONCAT('%', :preferredLocation, '%')) THEN 2 "
                     +
                     "       ELSE 3 END, " +
                     "  CASE WHEN :query IS NOT NULL AND LOWER(pts.searchName) LIKE LOWER(CONCAT('%', :query, '%')) THEN 1 ELSE 2 END, "
                     +
                     "  pts.featuredOrder ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> searchWithLocationPreference(
                     @Param("query") String query,
                     @Param("preferredLocation") String preferredLocation,
                     Pageable pageable);

       /**
        * Find tenants with contact information available
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND (pts.contactEmail IS NOT NULL OR pts.contactPhone IS NOT NULL) " +
                     "AND (:city IS NULL OR LOWER(pts.city) = LOWER(:city)) " +
                     "ORDER BY " +
                     "  pts.isFeatured DESC, " +
                     "  CASE WHEN pts.contactEmail IS NOT NULL AND pts.contactPhone IS NOT NULL THEN 1 " +
                     "       WHEN pts.contactEmail IS NOT NULL OR pts.contactPhone IS NOT NULL THEN 2 " +
                     "       ELSE 3 END, " +
                     "  pts.featuredOrder ASC, " +
                     "  pts.searchName ASC")
       Page<PublicTenantSearch> findTenantsWithContactInfo(@Param("city") String city, Pageable pageable);

       /*
        * STATISTICS QUERIES
        */

       /**
        * Count total public tenants
        */
       @Query("SELECT COUNT(pts) FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true")
       Long countPublicTenants();

       /**
        * Count featured tenants
        */
       @Query("SELECT COUNT(pts) FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true AND pts.isFeatured = true")
       Long countFeaturedTenants();

       /**
        * Count tenants by city
        */
       @Query("SELECT COUNT(pts) FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.city) = LOWER(:city)")
       Long countTenantsByCity(@Param("city") String city);

       /**
        * Count tenants by department
        */
       @Query("SELECT COUNT(pts) FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND LOWER(pts.department) = LOWER(:department)")
       Long countTenantsByDepartment(@Param("department") String department);

       /**
        * Get tenant statistics summary
        */
       @Query("SELECT " +
                     "COUNT(pts) as totalTenants, " +
                     "COUNT(CASE WHEN pts.isFeatured = true THEN 1 END) as featuredTenants, " +
                     "COUNT(DISTINCT pts.city) as uniqueCities, " +
                     "COUNT(DISTINCT pts.department) as uniqueDepartments, " +
                     "COUNT(CASE WHEN pts.logoUrl IS NOT NULL THEN 1 END) as tenantsWithLogo, " +
                     "COUNT(CASE WHEN pts.websiteUrl IS NOT NULL THEN 1 END) as tenantsWithWebsite " +
                     "FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true")
       List<Object[]> getTenantStatisticsSummary();

       /**
        * Get newest tenants (based on last update)
        */
       @Query("SELECT pts FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "ORDER BY pts.lastUpdated DESC")
       List<PublicTenantSearch> findNewestTenants(Pageable pageable);

       /**
        * Get monthly tenant growth (based on last updated as proxy)
        */
       @Query("SELECT " +
                     "YEAR(pts.lastUpdated) as year, " +
                     "MONTH(pts.lastUpdated) as month, " +
                     "COUNT(pts) as tenantCount " +
                     "FROM PublicTenantSearch pts " +
                     "WHERE pts.isActive = true AND pts.isPublicVisible = true " +
                     "AND pts.lastUpdated >= :sinceDate " +
                     "GROUP BY YEAR(pts.lastUpdated), MONTH(pts.lastUpdated) " +
                     "ORDER BY year DESC, month DESC")
       List<Object[]> getMonthlyTenantActivity(@Param("sinceDate") LocalDateTime sinceDate);

       /*
        * NATIVE QUERIES FOR ADVANCED CASES
        */

       /**
        * Full-text search using PostgreSQL native search features
        */
       @Query(value = "SELECT * FROM public.public_tenants_search pts " +
                     "WHERE pts.is_active = true AND pts.is_public_visible = true " +
                     "AND pts.search_vector @@ plainto_tsquery('spanish', :query) " +
                     "ORDER BY " +
                     "  pts.is_featured DESC, " +
                     "  ts_rank(pts.search_vector, plainto_tsquery('spanish', :query)) DESC, " +
                     "  pts.featured_order ASC, " +
                     "  pts.search_name ASC", nativeQuery = true)
       List<PublicTenantSearch> fullTextSearchNative(@Param("query") String query, Pageable pageable);

       /**
        * Geographic clustering analysis
        */
       @Query(value = "SELECT " +
                     "pts.department, " +
                     "pts.city, " +
                     "COUNT(*) as tenant_count, " +
                     "COUNT(CASE WHEN pts.is_featured = true THEN 1 END) as featured_count, " +
                     "string_agg(DISTINCT pts.plan_type, ', ') as plan_types " +
                     "FROM public.public_tenants_search pts " +
                     "WHERE pts.is_active = true AND pts.is_public_visible = true " +
                     "GROUP BY pts.department, pts.city " +
                     "HAVING COUNT(*) >= :minTenants " +
                     "ORDER BY tenant_count DESC, featured_count DESC", nativeQuery = true)
       List<Object[]> getGeographicClustering(@Param("minTenants") int minTenants);

       /**
        * Advanced search with ranking and scoring
        */
       @Query(value = "SELECT *, " +
                     "CASE " +
                     "  WHEN LOWER(search_name) = LOWER(:query) THEN 100 " +
                     "  WHEN LOWER(search_name) LIKE LOWER(:query || '%') THEN 90 " +
                     "  WHEN LOWER(search_name) LIKE LOWER('%' || :query || '%') THEN 80 " +
                     "  WHEN LOWER(city) = LOWER(:query) THEN 70 " +
                     "  WHEN LOWER(department) = LOWER(:query) THEN 60 " +
                     "  WHEN LOWER(public_description) LIKE LOWER('%' || :query || '%') THEN 40 " +
                     "  ELSE 20 " +
                     "END as relevance_score " +
                     "FROM public.public_tenants_search pts " +
                     "WHERE pts.is_active = true AND pts.is_public_visible = true " +
                     "AND (:query = '' OR pts.search_text ILIKE '%' || :query || '%') " +
                     "ORDER BY " +
                     "  pts.is_featured DESC, " +
                     "  relevance_score DESC, " +
                     "  pts.featured_order ASC, " +
                     "  pts.search_name ASC", nativeQuery = true)
       List<PublicTenantSearch> advancedSearchWithScoring(@Param("query") String query, Pageable pageable);

       /**
        * Get tenant density by location (for heatmap visualization)
        */
       @Query(value = "SELECT " +
                     "pts.city, " +
                     "pts.department, " +
                     "COUNT(*) as density, " +
                     "AVG(CASE WHEN pts.is_featured THEN 1.0 ELSE 0.0 END) as featured_ratio, " +
                     "COUNT(CASE WHEN pts.logo_url IS NOT NULL THEN 1 END) as with_logo " +
                     "FROM public.public_tenants_search pts " +
                     "WHERE pts.is_active = true AND pts.is_public_visible = true " +
                     "AND pts.city IS NOT NULL AND pts.department IS NOT NULL " +
                     "GROUP BY pts.city, pts.department " +
                     "ORDER BY density DESC", nativeQuery = true)
       List<Object[]> getTenantDensityMap();

       /**
        * Find similar tenants based on location and plan
        */
       @Query(value = "SELECT s.* FROM public.public_tenants_search main " +
                     "JOIN public.public_tenants_search s ON (" +
                     "  (s.city = main.city OR s.department = main.department) " +
                     "  AND s.plan_type = main.plan_type " +
                     "  AND s.id != main.id " +
                     ") " +
                     "WHERE main.id = :tenantId " +
                     "AND s.is_active = true AND s.is_public_visible = true " +
                     "ORDER BY " +
                     "  CASE WHEN s.city = main.city THEN 1 ELSE 2 END, " +
                     "  s.is_featured DESC, " +
                     "  s.featured_order ASC, " +
                     "  s.search_name ASC " +
                     "LIMIT :limit", nativeQuery = true)
       List<PublicTenantSearch> findSimilarTenants(@Param("tenantId") UUID tenantId, @Param("limit") int limit);

       /**
        * Spring Data derived query methods
        */
       List<PublicTenantSearch> findByIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc();

       List<PublicTenantSearch> findByIsFeaturedTrueAndIsActiveTrueAndIsPublicVisibleTrueOrderByFeaturedOrderAsc();

       List<PublicTenantSearch> findByCityIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc(
                     String city);

       List<PublicTenantSearch> findByDepartmentIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc(
                     String department);

       List<PublicTenantSearch> findByCityIgnoreCaseAndDepartmentIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrueOrderBySearchNameAsc(
                     String city, String department);

       List<PublicTenantSearch> findByPlanTypeAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc(
                     String planType);

       List<PublicTenantSearch> findByPlanTypeInAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc(
                     List<String> planTypes);

       List<PublicTenantSearch> findBySearchNameContainingIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc(
                     String namePattern);

       List<PublicTenantSearch> findBySearchNameStartingWithIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrueOrderBySearchNameAsc(
                     String namePrefix);

       List<PublicTenantSearch> findByLogoUrlIsNotNullAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc();

       List<PublicTenantSearch> findByWebsiteUrlIsNotNullAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc();

       List<PublicTenantSearch> findByContactEmailIsNotNullAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc();

       List<PublicTenantSearch> findTop10ByIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescFeaturedOrderAsc();

       List<PublicTenantSearch> findFirst20ByIsFeaturedTrueAndIsActiveTrueAndIsPublicVisibleTrueOrderByFeaturedOrderAsc();

       List<PublicTenantSearch> findTop5ByCityIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrueOrderByIsFeaturedDescSearchNameAsc(
                     String city);

       boolean existsBySubdomainIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrue(String subdomain);

       boolean existsByCityIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrue(String city);

       boolean existsByPlanTypeAndIsActiveTrueAndIsPublicVisibleTrue(String planType);

       long countByIsActiveTrueAndIsPublicVisibleTrue();

       long countByIsFeaturedTrueAndIsActiveTrueAndIsPublicVisibleTrue();

       long countByCityIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrue(String city);

       long countByDepartmentIgnoreCaseAndIsActiveTrueAndIsPublicVisibleTrue(String department);

       long countByPlanTypeAndIsActiveTrueAndIsPublicVisibleTrue(String planType);

       @Query("SELECT DISTINCT pts.city FROM PublicTenantSearch pts WHERE pts.city IS NOT NULL AND pts.isActive = true AND pts.isPublicVisible = true ORDER BY pts.city")
       List<String> findDistinctCities();

       @Query("SELECT DISTINCT pts.department FROM PublicTenantSearch pts WHERE pts.department IS NOT NULL AND pts.isActive = true AND pts.isPublicVisible = true ORDER BY pts.department")
       List<String> findDistinctDepartments();

       @Query("SELECT DISTINCT pts.planType FROM PublicTenantSearch pts WHERE pts.planType IS NOT NULL AND pts.isActive = true AND pts.isPublicVisible = true ORDER BY pts.planType")
       List<String> findDistinctPlanTypes();
}
