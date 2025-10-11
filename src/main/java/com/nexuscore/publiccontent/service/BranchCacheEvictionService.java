package com.nexuscore.publiccontent.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service for managing cache eviction for branch-related data.
 * <p>
 * This service should be called whenever branch data is updated
 * to ensure cache consistency.
 * </p>
 *
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BranchCacheEvictionService {

    /**
     * Evict all branch caches for a specific tenant.
     * <p>
     * Call this when branches are added, updated, or deleted for a tenant.
     * </p>
     *
     * @param tenantId the tenant UUID
     */
    @CacheEvict(value = "tenant-branches", key = "#tenantId.toString()")
    public void evictBranchesCache(UUID tenantId) {
        log.info("🗑️ Evicted branch cache for tenant: {}", tenantId);
    }

    /**
     * Evict cache for a specific branch.
     * <p>
     * Call this when a specific branch is updated or deleted.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @param branchId the branch UUID
     */
    @CacheEvict(value = "tenant-branch-by-id", key = "#tenantId.toString() + '-' + #branchId.toString()")
    public void evictBranchByIdCache(UUID tenantId, UUID branchId) {
        log.info("🗑️ Evicted branch-by-id cache for tenant: {}, branch: {}", tenantId, branchId);
    }

    /**
     * Evict all branch-related caches for a tenant.
     * <p>
     * Call this for comprehensive cache clearing when major changes occur.
     * </p>
     *
     * @param tenantId the tenant UUID
     */
    @CacheEvict(value = {"tenant-branches", "tenant-branch-by-id"}, allEntries = true)
    public void evictAllBranchCaches(UUID tenantId) {
        log.info("🗑️ Evicted ALL branch caches for tenant: {}", tenantId);
    }

    /**
     * Evict campus-related caches for a tenant.
     * <p>
     * Call this when campus data changes.
     * </p>
     *
     * @param tenantId the tenant UUID
     */
    @CacheEvict(value = {"tenants-with-campuses", "campus-grades", "campus-academic-structure"}, 
                allEntries = true)
    public void evictCampusCaches(UUID tenantId) {
        log.info("🗑️ Evicted campus caches for tenant: {}", tenantId);
    }

    /**
     * Clear all public tenant-related caches.
     * <p>
     * Use this sparingly, only for major system updates.
     * </p>
     */
    @CacheEvict(value = {"public-tenants", "public-tenants-featured", "public-tenant-detail",
                         "tenants-with-branches", "tenants-with-campuses",
                         "tenant-branches", "tenant-branch-by-id"}, 
                allEntries = true)
    public void clearAllPublicCaches() {
        log.warn("🗑️ CLEARED ALL PUBLIC CACHES - This is a heavy operation");
    }
}