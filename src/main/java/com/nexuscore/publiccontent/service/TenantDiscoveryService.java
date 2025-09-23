package com.nexuscore.publiccontent.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.nexuscore.publiccontent.dto.search.TenantSearchCriteria;
import com.nexuscore.publiccontent.dto.TenantSearchResponseDto;
import com.nexuscore.publiccontent.dto.PublicTenantDetailDto;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import com.nexuscore.publiccontent.repository.PublicTenantSearchRepository;
import com.nexuscore.publiccontent.specification.PublicTenantSearchSpecification;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.HashMap;

/**
 * Tenant discovery read-only service.
 * <p>
 * Provides high-level, public, unauthenticated read operations for discovering
 * tenants by relevance, location, plan type and suggestions. Built on top of
 * PublicTenantSearchRepository and Specifications to ensure only active and
 * public-visible tenants are returned.
 * </p>
 *
 * <ul>
 *   <li>Featured and random selections for home/landing</li>
 *   <li>Suggestions (autocomplete) and relevance search</li>
 *   <li>Location-aware queries (city/department/nearby)</li>
 *   <li>Similarity discovery by plan/location</li>
 *   <li>Lightweight statistics for UI filters</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantDiscoveryService {

    private final PublicTenantSearchRepository tenantSearchRepository;

    // Constants for limits and defaults
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 100;
    private static final int DEFAULT_LIMIT = 10;
    private static final int DEFAULT_PAGE_SIZE = 12;

    /*
     * BASE SEARCH / DISCOVERY METHODS
     */

    /**
     * Search tenants using flexible criteria and pageable sorting.
     * Applies active/public filters by default via Specification.
     *
     * @param criteria search criteria (query, city, department, plan, featured, etc.)
     * @return page of mapped TenantSearchResponseDto
     */
    public Page<TenantSearchResponseDto> search(TenantSearchCriteria criteria) {
        log.debug("Tenant discovery - search criteria: {}", criteria);
        
        var spec = PublicTenantSearchSpecification.buildSpecification(criteria);
        var pageable = criteria.toPageable();
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findAll(spec, pageable);
        
        log.info("Tenant discovery - found {} items (page {} of {})",
                results.getTotalElements(), results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /**
     * Get featured tenants page-ordered by featured order and name.
     *
     * @param pageable pagination and sorting
     * @return page of mapped TenantSearchResponseDto
     */
    public Page<TenantSearchResponseDto> findFeatured(Pageable pageable) {
        log.debug("Tenant discovery - finding featured tenants with pageable: {}", pageable);
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findAllFeaturedTenants(pageable);
        
        log.info("Tenant discovery - found {} featured items (page {} of {})",
                results.getTotalElements(), results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /**
     * Get a lightweight, random selection of public tenants for variety sections.
     *
     * @param limit number of items to return
     * @return list of mapped TenantSearchResponseDto
     */
    public List<TenantSearchResponseDto> random(int limit) {
        log.debug("Tenant discovery - finding random tenants with limit: {}", limit);
        
        int validLimit = validateLimit(limit);
        List<PublicTenantSearch> results = tenantSearchRepository.findRandomTenants(validLimit);
        
        log.info("Tenant discovery - found {} random items", results.size());
        
        return results.stream()
                .map(this::mapToTenantSearchResponse)
                .toList();
    }

    /*
     * DIRECT IDENTIFIER METHODS
     */

    /**
     * Resolve a public tenant by subdomain.
     *
     * @param subdomain target subdomain
     * @return optional detail dto if present and public
     */
    public Optional<PublicTenantDetailDto> findBySubdomain(String subdomain) {
        log.debug("Tenant discovery - finding by subdomain: {}", subdomain);
        
        if (subdomain == null || subdomain.trim().isEmpty()) {
            log.warn("Tenant discovery - subdomain is null or empty");
            return Optional.empty();
        }
        
        Optional<PublicTenantSearch> tenant = tenantSearchRepository.findBySubdomainAndPublic(subdomain.trim().toLowerCase());
        
        if (tenant.isEmpty()) {
            log.warn("Tenant not found for subdomain={}", subdomain);
            return Optional.empty();
        }
        
        log.info("Tenant discovery - found tenant for subdomain: {}", subdomain);
        return Optional.of(mapToTenantDetail(tenant.get()));
    }

    /**
     * Resolve a public tenant by id.
     *
     * @param id tenant uuid
     * @return optional detail dto if present and public
     */
    public Optional<PublicTenantDetailDto> findById(UUID id) {
        log.debug("Tenant discovery - finding by id: {}", id);
        
        if (id == null) {
            log.warn("Tenant discovery - id is null");
            return Optional.empty();
        }
        
        Optional<PublicTenantSearch> tenant = tenantSearchRepository.findByIdAndPublic(id);
        
        if (tenant.isEmpty()) {
            log.warn("Tenant not found for id={}", id);
            return Optional.empty();
        }
        
        log.info("Tenant discovery - found tenant for id: {}", id);
        return Optional.of(mapToTenantDetail(tenant.get()));
    }

    /*
     * SUGGESTIONS AND RELEVANCE METHODS
     */

    /**
     * Autocomplete suggestions starting with a prefix matched against searchName.
     *
     * @param prefix user-typed prefix
     * @param limit max suggestions
     * @return list of mapped TenantSearchResponseDto
     */
    @Cacheable(value = "public-suggestions", key = "#prefix + '|' + #limit")
    public List<TenantSearchResponseDto> suggestions(String prefix, int limit) {
        log.debug("Tenant discovery - finding suggestions for prefix: {} with limit: {}", prefix, limit);
        
        if (prefix == null || prefix.trim().isEmpty()) {
            log.warn("Tenant discovery - prefix is null or empty");
            return List.of();
        }
        
        int validLimit = validateLimit(limit);
        Pageable pageable = org.springframework.data.domain.PageRequest.of(0, validLimit);
        
        List<PublicTenantSearch> results = tenantSearchRepository.findSearchSuggestions(prefix.trim(), pageable);
        
        log.info("Tenant discovery - found {} suggestions for prefix: {}", results.size(), prefix);
        
        return results.stream()
                .map(this::mapToTenantSearchResponse)
                .toList();
    }

    /**
     * Search emphasizing name/exact/prefix matches and basic relevance ordering.
     *
     * @param query search query
     * @param pageable pagination
     * @return page of mapped TenantSearchResponseDto
     */
    @Cacheable(value = "public-tenants", keyGenerator = "publicApiKeyGenerator")
    public Page<TenantSearchResponseDto> searchWithRelevance(String query, Pageable pageable) {
        log.debug("Tenant discovery - searching with relevance for query: {} with pageable: {}", query, pageable);
        
        if (query == null || query.trim().isEmpty()) {
            log.warn("Tenant discovery - query is null or empty");
            return Page.empty(pageable);
        }
        
        Page<PublicTenantSearch> results = tenantSearchRepository.searchTenantsWithRelevance(query.trim(), pageable);
        
        log.info("Tenant discovery - found {} items with relevance (page {} of {})",
                results.getTotalElements(), results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /*
     * LOCATION-BASED METHODS
     */

    /**
     * Find tenants by exact city (case-insensitive).
     *
     * @param city exact city name
     * @param pageable pagination
     * @return page of mapped TenantSearchResponseDto
     */
    public Page<TenantSearchResponseDto> byCity(String city, Pageable pageable) {
        log.debug("Tenant discovery - finding by city: {} with pageable: {}", city, pageable);
        
        if (city == null || city.trim().isEmpty()) {
            log.warn("Tenant discovery - city is null or empty");
            return Page.empty(pageable);
        }
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findTenantsByCity(city.trim(), pageable);
        
        log.info("Tenant discovery - found {} items in city: {} (page {} of {})",
                results.getTotalElements(), city, results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /**
     * Find tenants by exact department (case-insensitive).
     *
     * @param department exact department/state name
     * @param pageable pagination
     * @return page of mapped TenantSearchResponseDto
     */
    public Page<TenantSearchResponseDto> byDepartment(String department, Pageable pageable) {
        log.debug("Tenant discovery - finding by department: {} with pageable: {}", department, pageable);
        
        if (department == null || department.trim().isEmpty()) {
            log.warn("Tenant discovery - department is null or empty");
            return Page.empty(pageable);
        }
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findTenantsByDepartment(department.trim(), pageable);
        
        log.info("Tenant discovery - found {} items in department: {} (page {} of {})",
                results.getTotalElements(), department, results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /**
     * Find tenants near a location (contains on city/department/address).
     *
     * @param location location token
     * @param pageable pagination
     * @return page of mapped TenantSearchResponseDto
     */
    public Page<TenantSearchResponseDto> nearLocation(String location, Pageable pageable) {
        log.debug("Tenant discovery - finding near location: {} with pageable: {}", location, pageable);
        
        if (location == null || location.trim().isEmpty()) {
            log.warn("Tenant discovery - location is null or empty");
            return Page.empty(pageable);
        }
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findTenantsNearLocation(location.trim(), pageable);
        
        log.info("Tenant discovery - found {} items near location: {} (page {} of {})",
                results.getTotalElements(), location, results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /*
     * SIMILARITY AND PLAN METHODS
     */

    /**
     * Find tenants similar to a given tenant by location and plan.
     *
     * @param tenantId base tenant id
     * @param limit max similar items
     * @return list of mapped TenantSearchResponseDto
     */
    public List<TenantSearchResponseDto> similarTo(UUID tenantId, int limit) {
        log.debug("Tenant discovery - finding similar to tenant: {} with limit: {}", tenantId, limit);
        
        if (tenantId == null) {
            log.warn("Tenant discovery - tenantId is null");
            return List.of();
        }
        
        int validLimit = validateLimit(limit);
        List<PublicTenantSearch> results = tenantSearchRepository.findSimilarTenants(tenantId, validLimit);
        
        log.info("Tenant discovery - found {} similar items for tenant: {}", results.size(), tenantId);
        
        return results.stream()
                .map(this::mapToTenantSearchResponse)
                .toList();
    }

    /**
     * Find tenants by plan type (e.g., Oro, Plata, etc.).
     *
     * @param planType plan type
     * @param pageable pagination
     * @return page of mapped TenantSearchResponseDto
     */
    public Page<TenantSearchResponseDto> byPlan(String planType, Pageable pageable) {
        log.debug("Tenant discovery - finding by plan: {} with pageable: {}", planType, pageable);
        
        if (planType == null || planType.trim().isEmpty()) {
            log.warn("Tenant discovery - planType is null or empty");
            return Page.empty(pageable);
        }
        
        Page<PublicTenantSearch> results = tenantSearchRepository.findTenantsByPlan(planType.trim(), pageable);
        
        log.info("Tenant discovery - found {} items with plan: {} (page {} of {})",
                results.getTotalElements(), planType, results.getNumber(), results.getTotalPages());
        
        return results.map(this::mapToTenantSearchResponse);
    }

    /*
     * LIGHTWEIGHT STATISTICS METHODS
     */

    /**
     * Get distinct filterable values for city, department and planType.
     *
     * @return map with keys: cities, departments, planTypes
     */
    public Map<String, List<String>> distinctFilters() {
        log.debug("Tenant discovery - getting distinct filters");
        
        Map<String, List<String>> filters = new HashMap<>();
        
        List<String> cities = tenantSearchRepository.findDistinctCities();
        List<String> departments = tenantSearchRepository.findDistinctDepartments();
        List<String> planTypes = tenantSearchRepository.findDistinctPlanTypes();
        
        filters.put("cities", cities);
        filters.put("departments", departments);
        filters.put("planTypes", planTypes);
        
        log.info("Tenant discovery - retrieved distinct filters: {} cities, {} departments, {} planTypes",
                cities.size(), departments.size(), planTypes.size());
        
        return filters;
    }

    /*
     * PRIVATE UTILITY METHODS
     */

    /**
     * Map PublicTenantSearch entity into TenantSearchResponseDto.
     *
     * @param entity source entity
     * @return response dto
     */
    private TenantSearchResponseDto mapToTenantSearchResponse(PublicTenantSearch entity) {
        return TenantSearchResponseDto.fromEntity(entity);
    }

    /**
     * Map PublicTenantSearch entity into PublicTenantDetailDto.
     *
     * @param entity source entity
     * @return detail dto
     */
    private PublicTenantDetailDto mapToTenantDetail(PublicTenantSearch entity) {
        return PublicTenantDetailDto.fromSearchEntity(entity);
    }

    /**
     * Validate and normalize limit parameter.
     *
     * @param limit input limit
     * @return validated limit within bounds
     */
    private int validateLimit(int limit) {
        if (limit < MIN_LIMIT) {
            log.warn("Tenant discovery - limit {} is below minimum {}, using {}", limit, MIN_LIMIT, MIN_LIMIT);
            return MIN_LIMIT;
        }
        if (limit > MAX_LIMIT) {
            log.warn("Tenant discovery - limit {} exceeds maximum {}, using {}", limit, MAX_LIMIT, MAX_LIMIT);
            return MAX_LIMIT;
        }
        return limit;
    }
}
