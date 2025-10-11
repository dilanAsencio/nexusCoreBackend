package com.nexuscore.publiccontent.service;

import com.nexuscore.publiccontent.dto.TenantWithCampusesDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for retrieving tenants with their campuses for public API.
 * <p>
 * This service delegates to TenantCampusCacheService to ensure proper
 * cache interception by Spring's proxy mechanism.
 * </p>
 *
 * @author NexusCore Development Team
 * @version 1.1
 * @since 2025-01-01
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantCampusService {

    private final TenantCampusCacheService cacheService;

    /**
     * Retrieves all active tenants with their active campuses.
     * <p>
     * Results are cached for 5 minutes by the delegated cache service.
     * Supports pagination and sorting.
     * </p>
     *
     * @param pageable pagination and sorting parameters
     * @return page of tenants with their campuses
     */
    public Page<TenantWithCampusesDto> getAllTenantsWithCampuses(Pageable pageable) {
        log.info("🔵 Retrieving all tenants with campuses - page: {}, size: {}", 
                 pageable.getPageNumber(), pageable.getPageSize());
        
        long startTime = System.currentTimeMillis();
        
        Page<TenantWithCampusesDto> result = cacheService
            .getAllTenantsWithCampusesCached(pageable)
            .toPage();
        
        long duration = System.currentTimeMillis() - startTime;
        log.info("✅ Retrieved tenants with campuses in {}ms", duration);
        
        return result;
    }
}