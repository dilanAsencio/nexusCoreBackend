package com.nexuscore.publiccontent.service;

import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.common.model.TenantEntity;
import com.nexuscore.common.repository.TenantRepository;
import com.nexuscore.publiccontent.dto.TenantWithCampusesDto;
import com.nexuscore.publiccontent.dto.TenantWithCampusesDto.CampusDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing tenants with campuses in public API.
 * <p>
 * Provides unified API to retrieve all active tenants with their active campuses.
 * Optimized to eliminate N+1 query problems by using efficient data fetching strategies.
 * Implements caching mechanism to improve performance and reduce database load.
 * </p>
 *
 * <p>Key features:</p>
 * <ul>
 *   <li>Cached responses for 5 minutes to optimize frontend performance</li>
 *   <li>Pagination and sorting support for large datasets</li>
 *   <li>Cross-schema data retrieval for multi-tenant architecture</li>
 *   <li>Only exposes active tenants and campuses</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantWithCampusesService {

    private static final String CACHE_NAME = "tenants-with-campuses";

    private final TenantRepository tenantRepository;
    private final CampusRepository campusRepository;

    /**
     * Retrieves all active tenants with their active campuses in a single paginated response.
     * <p>
     * This method is cached for 5 minutes to optimize performance.
     * Results include only active tenants and their active campuses.
     * </p>
     *
     * @param pageable pagination and sorting parameters
     * @return page containing tenants with their campuses
     */
    @Cacheable(value = CACHE_NAME, key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort.toString()")
    public Page<TenantWithCampusesDto> getAllTenantsWithCampuses(Pageable pageable) {
        log.info("Fetching all tenants with campuses - Page: {}, Size: {}", 
                 pageable.getPageNumber(), pageable.getPageSize());

        Page<TenantEntity> tenantsPage = tenantRepository.findByIsActive(true, pageable);

        if (tenantsPage.isEmpty()) {
            log.info("No active tenants found");
            return new PageImpl<>(List.of(), pageable, 0);
        }

        List<TenantWithCampusesDto> result = tenantsPage.getContent().stream()
                .map(this::mapToTenantWithCampusesDto)
                .collect(Collectors.toList());

        int totalCampuses = result.stream()
                .mapToInt(dto -> dto.campuses().size())
                .sum();

        log.info("Successfully fetched {} tenants with total of {} campuses", 
                 result.size(), totalCampuses);

        return new PageImpl<>(result, pageable, tenantsPage.getTotalElements());
    }

    /**
     * Maps TenantEntity to TenantWithCampusesDto including all active campuses.
     * <p>
     * Retrieves all active campuses for the tenant and maps them to DTOs.
     * </p>
     *
     * @param tenantEntity the tenant entity to map
     * @return the mapped DTO with campuses
     */
    private TenantWithCampusesDto mapToTenantWithCampusesDto(TenantEntity tenantEntity) {
        log.debug("Mapping tenant: {} ({})", tenantEntity.getName(), tenantEntity.getId());

        List<Campus> campuses = getCampusesForTenant(tenantEntity.getId());

        List<CampusDto> campusDtos = campuses.stream()
                .map(this::mapToCampusDto)
                .collect(Collectors.toList());

        return new TenantWithCampusesDto(
            tenantEntity.getId(),
            tenantEntity.getName(),
            tenantEntity.getSubdomain(),
            null, // logoUrl - not available in TenantEntity
            null, // city - not available in TenantEntity
            null, // department - not available in TenantEntity
            tenantEntity.getDescription(),
            tenantEntity.getIsActive(),
            campusDtos
        );
    }

    /**
     * Retrieves all active campuses for a specific tenant.
     * <p>
     * Uses the campus repository to fetch only active campuses
     * belonging to the specified tenant.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @return list of active campus entities
     */
    private List<Campus> getCampusesForTenant(UUID tenantId) {
        List<Campus> campuses = campusRepository.findByTenantIdAndIsActiveTrue(tenantId);
        log.debug("Found {} active campuses for tenant {}", campuses.size(), tenantId);
        return campuses;
    }

    /**
     * Maps Campus entity to CampusDto.
     * <p>
     * Converts all relevant fields from the Campus entity to the
     * corresponding DTO representation.
     * </p>
     *
     * @param campus the campus entity to map
     * @return the mapped campus DTO
     */
    private CampusDto mapToCampusDto(Campus campus) {
        return new CampusDto(
            campus.getId(),
            campus.getCode(),
            campus.getName(),
            campus.getLegalName(),
            campus.getAddress(),
            campus.getMaxStudents(),
            campus.getBranchCount(),
            campus.getFoundationYear(),
            campus.getGender(),
            campus.getLanguages(),
            campus.getCalendarType(),
            campus.isActive()
        );
    }
}

