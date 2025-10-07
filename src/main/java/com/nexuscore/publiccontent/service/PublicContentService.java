package com.nexuscore.publiccontent.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.nexuscore.publiccontent.dto.search.TenantSearchCriteria;
import com.nexuscore.publiccontent.dto.TenantSearchResponseDto;
import com.nexuscore.publiccontent.dto.PublicTenantDetailDto;
import com.nexuscore.publiccontent.dto.NewsArticleResponseDto;
import com.nexuscore.publiccontent.dto.TestimonialResponseDto;
import com.nexuscore.publiccontent.dto.SystemInfoResponseDto;
import com.nexuscore.publiccontent.dto.TenantWithBranchesDto;
import com.nexuscore.publiccontent.dto.response.PublicBranchDto;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import com.nexuscore.publiccontent.repository.PublicTenantSearchRepository;
import com.nexuscore.publiccontent.repository.NewsArticleRepository;
import com.nexuscore.publiccontent.repository.TestimonialRepository;
import com.nexuscore.publiccontent.repository.SystemConfigurationRepository;
import com.nexuscore.publiccontent.specification.PublicTenantSearchSpecification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * Service for managing public content operations.
 * 
 * Provides comprehensive functionality for searching tenants, retrieving
 * public content, and generating system statistics for public APIs.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicContentService {

    private final PublicTenantSearchRepository tenantSearchRepository;
    private final NewsArticleRepository newsArticleRepository;
    private final TestimonialRepository testimonialRepository;
    private final SystemConfigurationRepository systemConfigRepository;
    private final TenantBranchService tenantBranchService;

    /*
     * TENANT SEARCH METHODS
     */

    /**
     * Search tenants using dynamic criteria.
     * 
     * @param criteria Search criteria containing filters and options
     * @return Page of tenant search results
     */
    public Page<TenantSearchResponseDto> searchTenants(TenantSearchCriteria criteria) {
        log.debug("Searching tenants with criteria: {}", criteria);
        
        Specification<PublicTenantSearch> spec = PublicTenantSearchSpecification.buildSpecification(criteria);
        Page<PublicTenantSearch> results = tenantSearchRepository.findAll(spec, criteria.toPageable());
        
        log.info("Found {} tenants for criteria: {}", results.getTotalElements(), criteria);
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /**
     * Find featured tenants.
     * 
     * @param pageable Pagination parameters
     * @return Page of featured tenant results
     */
    public Page<TenantSearchResponseDto> findFeaturedTenants(Pageable pageable) {
        log.debug("Finding featured tenants with pageable: {}", pageable);
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findAllFeaturedTenants(pageable);
        
        log.info("Found {} featured tenants", results.getTotalElements());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /**
     * Find tenant by subdomain.
     * 
     * @param subdomain Tenant subdomain
     * @return Optional tenant detail or empty if not found
     */
    public Optional<PublicTenantDetailDto> findTenantBySubdomain(String subdomain) {
        log.debug("Finding tenant by subdomain: {}", subdomain);
        
        if (subdomain == null || subdomain.trim().isEmpty()) {
            log.warn("Subdomain is null or empty");
            return Optional.empty();
        }
        
        Optional<PublicTenantSearch> tenant = tenantSearchRepository.findBySubdomainAndPublic(subdomain.trim().toLowerCase());
        
        if (tenant.isEmpty()) {
            log.warn("No tenant found with subdomain: {}", subdomain);
            return Optional.empty();
        }
        
        log.info("Found tenant with subdomain: {}", subdomain);
        return Optional.of(mapToTenantDetailResponse(tenant.get()));
    }

    /**
     * Find tenant by ID.
     * 
     * @param tenantId Tenant UUID
     * @return Optional tenant detail or empty if not found
     */
    public Optional<PublicTenantDetailDto> findTenantById(UUID tenantId) {
        log.debug("Finding tenant by ID: {}", tenantId);
        
        if (tenantId == null) {
            log.warn("Tenant ID is null");
            return Optional.empty();
        }
        
        Optional<PublicTenantSearch> tenant = tenantSearchRepository.findByIdAndPublic(tenantId);
        
        if (tenant.isEmpty()) {
            log.warn("No tenant found with ID: {}", tenantId);
            return Optional.empty();
        }
        
        log.info("Found tenant with ID: {}", tenantId);
        return Optional.of(mapToTenantDetailResponse(tenant.get()));
    }

    /**
     * Find random selection of tenants.
     * 
     * @param limit Maximum number of tenants to return
     * @return List of random tenant results
     */
    public List<TenantSearchResponseDto> findRandomTenants(int limit) {
        log.debug("Finding random tenants with limit: {}", limit);
        
        if (limit <= 0) {
            log.warn("Invalid limit for random tenants: {}", limit);
            return List.of();
        }
        
        List<PublicTenantSearch> results = tenantSearchRepository.findRandomTenants(limit);
        
        log.info("Found {} random tenants", results.size());
        
        return results.stream()
                .map(this::mapToTenantSearchResponse)
                .toList();
    }

    /**
     * Get all public tenants with their branches in a single unified response.
     * <p>
     * This method optimizes frontend performance by returning all active tenants
     * with their active branches in one call, eliminating N+1 queries.
     * Results are cached for 5 minutes.
     * </p>
     *
     * @param page Page number (0-based)
     * @param size Page size (max 100)
     * @param sort Sort specification in format "property,direction" (e.g., "tenantName,asc")
     * @return Paginated response with tenants and their branches
     */
    @Cacheable(
        value = "tenants-with-branches",
        key = "'page:' + #page + ':size:' + #size + ':sort:' + #sort",
        unless = "#result == null || #result.isEmpty()"
    )
    public Page<TenantWithBranchesDto> getTenantsWithBranches(int page, int size, String sort) {
        log.debug("Getting tenants with branches - page: {}, size: {}, sort: {}", page, size, sort);
        
        Sort sortObj = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        
        Page<PublicTenantSearch> tenantsPage = tenantSearchRepository.findAllPublicTenants(pageable);
        
        log.info("Found {} tenants for page {}", tenantsPage.getTotalElements(), page);
        
        List<TenantWithBranchesDto> tenantsWithBranches = tenantsPage.getContent().stream()
            .<TenantWithBranchesDto>map(tenant -> {
                List<PublicBranchDto> publicBranches = tenantBranchService.listBranches(tenant.getId());
                
                List<TenantWithBranchesDto.BranchDto> branches = publicBranches.stream()
                    .map(branch -> new TenantWithBranchesDto.BranchDto(
                        branch.getId(),
                        branch.getName(),
                        branch.getAddress(),
                        branch.getCity(),
                        branch.getPhone(),
                        branch.getIsActive()
                    ))
                    .toList();
                
                return new TenantWithBranchesDto(
                    tenant.getId(),
                    tenant.getName(),
                    tenant.getSubdomain(),
                    tenant.getLogoUrl(),
                    tenant.getCity(),
                    tenant.getDepartment(),
                    tenant.getPublicDescription(),
                    tenant.getIsActive(),
                    branches
                );
            })
            .toList();
        
        log.info("Mapped {} tenants with their branches", tenantsWithBranches.size());
        
        return new PageImpl<>(tenantsWithBranches, pageable, tenantsPage.getTotalElements());
    }

    /**
     * Parse sort string to Sort object.
     * Format: "property,direction" (e.g., "tenantName,asc" or "city,desc")
     * Defaults to "tenantName,asc" if invalid.
     *
     * @param sort Sort string
     * @return Sort object
     */
    private Sort parseSort(String sort) {
        if (sort == null || sort.trim().isEmpty()) {
            return Sort.by(Sort.Direction.ASC, "tenantName");
        }
        
        String[] parts = sort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = Sort.Direction.ASC;
        
        if (parts.length > 1) {
            String dirStr = parts[1].trim().toUpperCase();
            if ("DESC".equals(dirStr)) {
                direction = Sort.Direction.DESC;
            }
        }
        
        log.debug("Parsed sort: property={}, direction={}", property, direction);
        return Sort.by(direction, property);
    }

    /*
     * PUBLIC CONTENT METHODS
     */

    /**
     * Get published news articles.
     * 
     * @param pageable Pagination parameters
     * @return Page of published news articles
     */
    public Page<NewsArticleResponseDto> getPublishedNews(Pageable pageable) {
        log.debug("Getting published news with pageable: {}", pageable);
        
        Page<com.nexuscore.publiccontent.model.NewsArticle> results = newsArticleRepository.findAllPublishedArticles(pageable);
        
        log.info("Found {} published news articles", results.getTotalElements());
        
        return results.map(NewsArticleResponseDto::fromEntityForList);
    }

    /**
     * Get featured news articles.
     * 
     * @param limit Maximum number of articles to return
     * @return List of featured news articles
     */
    public List<NewsArticleResponseDto> getFeaturedNews(int limit) {
        log.debug("Getting featured news with limit: {}", limit);
        
        if (limit <= 0) {
            log.warn("Invalid limit for featured news: {}", limit);
            return List.of();
        }
        
        List<com.nexuscore.publiccontent.model.NewsArticle> results = newsArticleRepository.findLatestFeaturedForHomepage(
                org.springframework.data.domain.PageRequest.of(0, limit));
        
        // Limit results if needed
        if (results.size() > limit) {
            results = results.subList(0, limit);
        }
        
        log.info("Found {} featured news articles", results.size());
        
        return results.stream()
                .map(NewsArticleResponseDto::fromEntityForList)
                .toList();
    }

    /**
     * Get approved testimonials.
     * 
     * @param pageable Pagination parameters
     * @return Page of approved testimonials
     */
    public Page<TestimonialResponseDto> getApprovedTestimonials(Pageable pageable) {
        log.debug("Getting approved testimonials with pageable: {}", pageable);
        
        Page<com.nexuscore.publiccontent.model.Testimonial> results = testimonialRepository.findAllApprovedTestimonials(pageable);
        
        log.info("Found {} approved testimonials", results.getTotalElements());
        
        return results.map(TestimonialResponseDto::fromEntityForPublic);
    }

    /**
     * Get featured testimonials.
     * 
     * @param limit Maximum number of testimonials to return
     * @return List of featured testimonials
     */
    public List<TestimonialResponseDto> getFeaturedTestimonials(int limit) {
        log.debug("Getting featured testimonials with limit: {}", limit);
        
        if (limit <= 0) {
            log.warn("Invalid limit for featured testimonials: {}", limit);
            return List.of();
        }
        
        List<com.nexuscore.publiccontent.model.Testimonial> results = testimonialRepository.findTop10ByIsFeaturedTrueAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc();
        
        // Limit results if needed
        if (results.size() > limit) {
            results = results.subList(0, limit);
        }
        
        log.info("Found {} featured testimonials", results.size());
        
        return results.stream()
                .map(TestimonialResponseDto::fromEntityForPublic)
                .toList();
    }

    /*
     * STATISTICS METHODS
     */

    /**
     * Get system information.
     * 
     * @return System information response
     */
    public SystemInfoResponseDto getSystemInfo() {
        log.debug("Getting system information");
        
        List<com.nexuscore.publiccontent.model.SystemConfiguration> configs = systemConfigRepository.findAllPublicConfigurations();
        
        // Convertir List<SystemConfiguration> a Map<String, Object>
        Map<String, Object> configMap = configs.stream()
                .collect(Collectors.toMap(
                    com.nexuscore.publiccontent.model.SystemConfiguration::getConfigKey,
                    com.nexuscore.publiccontent.model.SystemConfiguration::getConfigValue
                ));
        
        SystemInfoResponseDto systemInfo = SystemInfoResponseDto.fromConfigurations(configMap);
        
        log.info("Retrieved system information with {} configurations", configs.size());
        
        return systemInfo;
    }

    /**
     * Get tenant statistics.
     * 
     * @return Map containing tenant statistics
     */
    public Map<String, Object> getTenantStatistics() {
        log.debug("Getting tenant statistics");
        
        Map<String, Object> stats = new HashMap<>();
        
        // Get basic counts
        Long totalTenants = tenantSearchRepository.countPublicTenants();
        Long featuredTenants = tenantSearchRepository.countFeaturedTenants();
        
        // Get plan distribution
        List<Object[]> planDistribution = tenantSearchRepository.getPlanDistribution();
        
        // Get location statistics
        List<Object[]> citiesWithCount = tenantSearchRepository.findCitiesWithTenantCount();
        List<Object[]> departmentsWithCount = tenantSearchRepository.findDepartmentsWithTenantCount();
        
        stats.put("totalTenants", totalTenants);
        stats.put("featuredTenants", featuredTenants);
        stats.put("planDistribution", planDistribution);
        stats.put("citiesWithCount", citiesWithCount);
        stats.put("departmentsWithCount", departmentsWithCount);
        
        log.info("Retrieved tenant statistics: {} total, {} featured", totalTenants, featuredTenants);
        
        return stats;
    }

    /**
     * Get location statistics.
     * 
     * @return Map containing location statistics
     */
    public Map<String, Object> getLocationStatistics() {
        log.debug("Getting location statistics");
        
        Map<String, Object> locationStats = new HashMap<>();
        
        // Get cities with tenant counts
        List<Object[]> citiesWithCount = tenantSearchRepository.findCitiesWithTenantCount();
        List<Object[]> departmentsWithCount = tenantSearchRepository.findDepartmentsWithTenantCount();
        List<Object[]> locationHierarchy = tenantSearchRepository.getLocationHierarchy();
        
        locationStats.put("citiesWithCount", citiesWithCount);
        locationStats.put("departmentsWithCount", departmentsWithCount);
        locationStats.put("locationHierarchy", locationHierarchy);
        
        log.info("Retrieved location statistics: {} cities, {} departments", 
                citiesWithCount.size(), departmentsWithCount.size());
        
        return locationStats;
    }

    /*
     * UTILITY METHODS
     */

    /**
     * Map PublicTenantSearch entity to TenantSearchResponseDto.
     * 
     * @param entity PublicTenantSearch entity
     * @return TenantSearchResponseDto
     */
    private TenantSearchResponseDto mapToTenantSearchResponse(PublicTenantSearch entity) {
        return TenantSearchResponseDto.fromEntity(entity);
    }

    /**
     * Map PublicTenantSearch entity to PublicTenantDetailDto.
     * 
     * @param entity PublicTenantSearch entity
     * @return PublicTenantDetailDto
     */
    private PublicTenantDetailDto mapToTenantDetailResponse(PublicTenantSearch entity) {
        return PublicTenantDetailDto.fromSearchEntity(entity);
    }
}
