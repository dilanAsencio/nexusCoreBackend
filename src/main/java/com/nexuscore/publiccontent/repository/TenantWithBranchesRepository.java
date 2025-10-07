package com.nexuscore.publiccontent.repository;

import com.nexuscore.publiccontent.model.PublicTenantSearch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for optimized tenant and branch queries.
 * <p>
 * Provides specialized query methods for retrieving tenant information
 * along with associated branch data in optimized ways. Used primarily
 * by the unified tenants-with-branches API endpoint.
 * </p>
 * <p>
 * Note: This repository operates on the public schema and returns data
 * from PublicTenantSearch entity. Branch information must be fetched
 * separately due to multi-tenant schema architecture where branches
 * reside in tenant-specific schemas.
 * </p>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface TenantWithBranchesRepository extends JpaRepository<PublicTenantSearch, UUID> {

    /**
     * Finds all publicly visible tenants with pagination support.
     * <p>
     * Returns only tenants that are marked as active and publicly visible.
     * Results can be sorted by any PublicTenantSearch field.
     * </p>
     *
     * @param pageable Pagination and sorting parameters
     * @return Page of publicly visible tenants
     */
    Page<PublicTenantSearch> findAllByIsPublicVisibleTrueAndIsActiveTrue(Pageable pageable);

    /**
     * Finds all publicly visible tenants using explicit query.
     * <p>
     * Optimized query that fetches only necessary fields for the
     * unified tenants-with-branches response.
     * </p>
     *
     * @param pageable Pagination and sorting parameters
     * @return Page of publicly visible tenants
     */
    @Query("SELECT t FROM PublicTenantSearch t WHERE t.isPublicVisible = true AND t.isActive = true")
    Page<PublicTenantSearch> findAllPublicVisibleTenants(Pageable pageable);

    /**
     * Finds all publicly visible tenants by their IDs.
     * <p>
     * Useful for batch fetching when you have a list of tenant IDs
     * and need to retrieve their full information efficiently.
     * </p>
     *
     * @param ids List of tenant UUIDs
     * @return List of matching tenants
     */
    List<PublicTenantSearch> findAllByIdInAndIsPublicVisibleTrueAndIsActiveTrue(List<UUID> ids);

    /**
     * Counts all publicly visible tenants.
     * <p>
     * Used for generating statistics and pagination metadata.
     * </p>
     *
     * @return Total count of publicly visible tenants
     */
    Long countByIsPublicVisibleTrueAndIsActiveTrue();

    /**
     * Searches publicly visible tenants by name, city or department.
     * <p>
     * Case-insensitive search across multiple fields.
     * </p>
     *
     * @param searchTerm Search term to match against tenant name, city, or department
     * @param pageable Pagination and sorting parameters
     * @return Page of matching tenants
     */
    @Query("SELECT t FROM PublicTenantSearch t WHERE " +
           "t.isPublicVisible = true AND t.isActive = true AND " +
           "(LOWER(t.searchName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.department) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<PublicTenantSearch> searchPublicTenants(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Finds featured publicly visible tenants.
     * <p>
     * Returns tenants ordered by featured_order for homepage display.
     * </p>
     *
     * @param pageable Pagination parameters
     * @return Page of featured tenants
     */
    @Query("SELECT t FROM PublicTenantSearch t WHERE " +
           "t.isPublicVisible = true AND t.isActive = true AND t.isFeatured = true " +
           "ORDER BY t.featuredOrder ASC, t.searchName ASC")
    Page<PublicTenantSearch> findFeaturedPublicTenants(Pageable pageable);
}