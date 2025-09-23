package com.nexuscore.common.schedule;

import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Cache eviction scheduler for automatic cache invalidation.
 * <p>
 * Provides scheduled cache eviction to ensure data freshness and prevent
 * stale data from being served. Evicts caches based on different schedules
 * depending on the data update frequency.
 * </p>
 *
 * <ul>
 *   <li>Tenant caches evicted after materialized view refresh</li>
 *   <li>Content caches evicted periodically</li>
 *   <li>System info caches evicted less frequently</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class CacheEvictionScheduler {

    private final CacheManager cacheManager;

    /**
     * Evict tenant-related caches after materialized view refresh.
     * <p>
     * Runs at minute 5 of every hour, assuming the materialized view
     * refresh job runs at minute 0 of every hour.
     * </p>
     */
    @Scheduled(cron = "0 5 * * * *") 
    public void evictTenantsCaches() {
        log.info("Starting scheduled eviction of tenant caches");
        
        evict("public-tenants");
        evict("public-tenants-featured");
        evict("public-tenants-random");
        evict("public-suggestions");
        evict("public-tenant-detail");
        
        log.info("Completed scheduled eviction of tenant caches");
    }

    /**
     * Evict content-related caches periodically.
     * <p>
     * Runs every 30 minutes to ensure fresh content is served.
     * </p>
     */
    @Scheduled(cron = "0 */30 * * * *")
    public void evictContentCaches() {
        log.info("Starting scheduled eviction of content caches");
        
        evict("public-news");
        evict("public-news-featured");
        evict("public-news-recent");
        evict("public-news-popular");
        evict("public-testimonials");
        evict("public-testimonials-featured");
        evict("public-testimonials-recent");
        evict("public-testimonials-by-tenant");
        
        log.info("Completed scheduled eviction of content caches");
    }

    /**
     * Evict system and analytics caches less frequently.
     * <p>
     * Runs every 2 hours since system info changes less frequently.
     * </p>
     */
    @Scheduled(cron = "0 0 */2 * * *")
    public void evictSystemCaches() {
        log.info("Starting scheduled eviction of system caches");
        
        evict("public-system-info");
        evict("public-analytics-stats");
        
        log.info("Completed scheduled eviction of system caches");
    }

    /**
     * Evict all public caches (emergency/manual trigger).
     * <p>
     * This method can be called manually or triggered by events
     * when a complete cache refresh is needed.
     * </p>
     */
    public void evictAllPublicCaches() {
        log.warn("Starting manual eviction of ALL public caches");
        
        evict("public-tenants");
        evict("public-tenants-featured");
        evict("public-tenants-random");
        evict("public-suggestions");
        evict("public-tenant-detail");
        
        evict("public-news");
        evict("public-news-featured");
        evict("public-news-by-slug");
        evict("public-news-recent");
        evict("public-news-popular");
        
        evict("public-testimonials");
        evict("public-testimonials-featured");
        evict("public-testimonials-by-tenant");
        evict("public-testimonials-recent");
        
        evict("public-system-info");
        evict("public-analytics-stats");
        
        log.warn("Completed manual eviction of ALL public caches");
    }

    /**
     * Evict specific cache by name.
     *
     * @param cacheName name of the cache to evict
     */
    public void evictCache(String cacheName) {
        log.info("Manually evicting cache: {}", cacheName);
        evict(cacheName);
    }

    /**
     * Evict caches related to a specific tenant.
     * <p>
     * Useful when tenant data changes and we need to invalidate
     * tenant-specific caches.
     * </p>
     *
     * @param tenantId tenant ID for targeted eviction
     */
    public void evictTenantRelatedCaches(String tenantId) {
        log.info("Evicting caches related to tenant: {}", tenantId);
        
        evict("public-tenants");
        evict("public-tenants-featured");
        evict("public-tenant-detail");
        evict("public-testimonials-by-tenant");
        
        log.info("Completed eviction of caches for tenant: {}", tenantId);
    }

    /**
     * Get cache statistics for monitoring.
     *
     * @return map of cache names to their status
     */
    public java.util.Map<String, String> getCacheStatus() {
        java.util.Map<String, String> status = new java.util.HashMap<>();
        
        String[] cacheNames = {
            "public-tenants", "public-tenants-featured", "public-tenants-random",
            "public-suggestions", "public-tenant-detail",
            "public-news", "public-news-featured", "public-news-by-slug",
            "public-news-recent", "public-news-popular",
            "public-testimonials", "public-testimonials-featured",
            "public-testimonials-by-tenant", "public-testimonials-recent",
            "public-system-info", "public-analytics-stats"
        };
        
        for (String cacheName : cacheNames) {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                status.put(cacheName, "ACTIVE");
            } else {
                status.put(cacheName, "NOT_FOUND");
            }
        }
        
        return status;
    }

    /**
     * Private method to evict a specific cache.
     *
     * @param cacheName name of the cache to evict
     */
    private void evict(String cacheName) {
        try {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
                log.debug("Successfully evicted cache: {}", cacheName);
            } else {
                log.warn("Cache not found for eviction: {}", cacheName);
            }
        } catch (Exception e) {
            log.error("Failed to evict cache: {}", cacheName, e);
        }
    }
}
