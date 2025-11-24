package com.nexuscore.publiccontent.controller;

import com.nexuscore.publiccontent.dto.search.TenantSearchCriteria;
import com.nexuscore.publiccontent.dto.AnalyticsTrackRequestDto;
import com.nexuscore.publiccontent.dto.response.PublicBranchDto;
import com.nexuscore.publiccontent.dto.TenantWithBranchesDto;
import com.nexuscore.publiccontent.dto.PublicTenantDetailDto;
import com.nexuscore.publiccontent.dto.SystemInfoResponseDto;
import com.nexuscore.publiccontent.dto.TenantSearchResponseDto;
import com.nexuscore.publiccontent.dto.TestimonialResponseDto;
import com.nexuscore.publiccontent.service.PublicContentService;
import com.nexuscore.publiccontent.service.TenantDiscoveryService;
import com.nexuscore.publiccontent.service.TestimonialService;
import com.nexuscore.publiccontent.service.AnalyticsService;
import com.nexuscore.publiccontent.service.TenantBranchService;
import com.nexuscore.publiccontent.service.TenantCampusService;
import com.nexuscore.publiccontent.dto.TenantWithCampusesDto;
import com.nexuscore.publiccontent.dto.TerritoryDto;
import com.nexuscore.common.service.TerritoryService;
import com.nexuscore.common.model.Territory;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Public API controller for unauthenticated access to public content.
 * <p>
 * Provides endpoints for discovering tenants, accessing news articles,
 * testimonials, system information, and analytics tracking. All endpoints
 * are publicly accessible without authentication.
 * </p>
 *
 * <ul>
 *   <li>Tenant discovery and search</li>
 *   <li>Public news and testimonials</li>
 *   <li>System information</li>
 *   <li>Anonymous analytics tracking</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@RestController
@RequestMapping("/api/public")
@Tag(name = "Public API", description = "Public endpoints for unauthenticated access to content")
@Validated
public class PublicContentController {

    private final PublicContentService publicContentService;
    private final TenantDiscoveryService tenantDiscoveryService;
    private final TestimonialService testimonialService;
    private final AnalyticsService analyticsService;
    private final TenantBranchService tenantBranchService;
    private final TenantCampusService tenantCampusService;
    private final TerritoryService territoryService;

    /**
     * Constructor for PublicContentController.
     *
     * @param publicContentService service for public content operations
     * @param tenantDiscoveryService service for tenant discovery
     * @param testimonialService service for testimonial operations
     * @param analyticsService service for analytics tracking
     * @param tenantBranchService service for tenant branch operations
     * @param tenantWithCampusesService service for tenant campus operations
     * @param territoryService service for territory operations
     */
    public PublicContentController(
            PublicContentService publicContentService,
            TenantDiscoveryService tenantDiscoveryService,
            TestimonialService testimonialService,
            AnalyticsService analyticsService,
            TenantBranchService tenantBranchService,
            TenantCampusService tenantCampusService,
            TerritoryService territoryService
    ) {
        this.publicContentService = publicContentService;
        this.tenantDiscoveryService = tenantDiscoveryService;
        this.testimonialService = testimonialService;
        this.analyticsService = analyticsService;
        this.tenantBranchService = tenantBranchService;
        this.tenantCampusService = tenantCampusService;
        this.territoryService = territoryService;
    }

    /**
     * List public tenants with filters and pagination.
     *
     * @param q search query for name, description, city, department
     * @param city filter by exact city name
     * @param department filter by exact department/state name
     * @param plan filter by plan type
     * @param featured filter for featured tenants only
     * @param hasContact filter for tenants with contact information
     * @param preferredLocation location preference for search
     * @param sortBy field to sort by
     * @param direction sort direction (ASC/DESC)
     * @param page page number (0-based)
     * @param size page size
     * @return page of tenant search results
     */
    @Operation(summary = "List public tenants with filters", 
               description = "Search and filter public tenants with pagination support")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tenants"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants")
    public Page<TenantSearchResponseDto> listTenants(
            @Parameter(description = "Search query for name, description, city, department")
            @RequestParam(name = "q", required = false) String q,
            
            @Parameter(description = "Filter by exact city name")
            @RequestParam(name = "city", required = false) String city,
            
            @Parameter(description = "Filter by exact department/state name")
            @RequestParam(name = "department", required = false) String department,
            
            @Parameter(description = "Filter by plan type")
            @RequestParam(name = "plan", required = false) String plan,
            
            @Parameter(description = "Filter for featured tenants only")
            @RequestParam(name = "featured", required = false) Boolean featured,
            
            @Parameter(description = "Filter for tenants with contact information")
            @RequestParam(name = "hasContact", required = false) Boolean hasContact,
            
            @Parameter(description = "Location preference for search")
            @RequestParam(name = "loc", required = false) String preferredLocation,
            
            @Parameter(description = "Field to sort by")
            @RequestParam(name = "sortBy", defaultValue = "searchName") String sortBy,
            
            @Parameter(description = "Sort direction (ASC/DESC)")
            @RequestParam(name = "direction", defaultValue = "ASC") String direction,
            
            @Parameter(description = "Page number (0-based)")
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            
            @Parameter(description = "Page size")
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(50) int size
    ) {
        TenantSearchCriteria criteria = TenantSearchCriteria.builder()
                .q(q)
                .city(city)
                .department(department)
                .planType(plan)
                .featuredOnly(featured)
                .hasContactInfo(hasContact)
                .sortBy(sortBy)
                .sortDir(direction)
                .page(page)
                .size(size)
                .build();

        return publicContentService.searchTenants(criteria);
    }

    /**
     * List all public tenants with their branches in a single unified response.
     * <p>
     * This endpoint optimizes frontend performance by returning all tenants
     * with their active branches in one call, eliminating the need for
     * N+1 HTTP requests (one for tenants + one per tenant for branches).
     * </p>
     * <p>
     * Results are paginated and cached for optimal performance.
     * Only returns active tenants with active branches.
     * </p>
     *
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20, max: 100)
     * @param sort sort specification in format "property,direction" (default: "tenantName,asc")
     * @return paginated response with tenants and their branches
     */
    @Operation(
        summary = "List all tenants with branches (unified API)",
        description = "Retrieves all active tenants with their active branches in a single paginated response. " +
                      "Optimized for frontend performance by eliminating N+1 queries. " +
                      "Supports pagination and sorting. Cached for 5 minutes."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tenants with branches"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters (page < 0 or size > 100)"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants-with-branches")
    public Page<TenantWithBranchesDto> getTenantsWithBranches(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(name = "page", defaultValue = "0") 
            @Min(value = 0, message = "Page number must be >= 0") 
            int page,
            
            @Parameter(description = "Page size (max 100)", example = "20")
            @RequestParam(name = "size", defaultValue = "20") 
            @Min(value = 1, message = "Page size must be >= 1")
            @Max(value = 100, message = "Page size must be <= 100") 
            int size,
            
            @Parameter(description = "Sort specification (format: property,direction)", example = "tenantName,asc")
            @RequestParam(name = "sort", defaultValue = "tenantName,asc") 
            String sort
    ) {
        return publicContentService.getTenantsWithBranches(page, size, sort);
    }

    /**
     * List all public tenants with their campuses in a single unified response.
     * <p>
     * This endpoint optimizes frontend performance by returning all tenants
     * with their active campuses in one call, eliminating the need for
     * N+1 HTTP requests (one for tenants + one per tenant for campuses).
     * </p>
     * <p>
     * Results are paginated and cached for optimal performance.
     * Only returns active tenants with active campuses.
     * </p>
     *
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20, max: 100)
     * @param sort sort specification in format "property,direction" (default: "tenantName,asc")
     * @return paginated response with tenants and their campuses
     */
    @Operation(
        summary = "List all tenants with campuses (unified API)",
        description = "Retrieves all active tenants with their active campuses in a single paginated response. " +
                      "Optimized for frontend performance by eliminating N+1 queries. " +
                      "Supports pagination and sorting. Cached for 5 minutes."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tenants with campuses"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters (page < 0 or size > 100)"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants-with-campuses")
    public Page<TenantWithCampusesDto> getTenantsWithCampuses(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(name = "page", defaultValue = "0") 
            @Min(value = 0, message = "Page number must be >= 0") 
            int page,
            
            @Parameter(description = "Page size (max 100)", example = "20")
            @RequestParam(name = "size", defaultValue = "20") 
            @Min(value = 1, message = "Page size must be >= 1")
            @Max(value = 100, message = "Page size must be <= 100") 
            int size,
            
            @Parameter(description = "Sort specification (format: property,direction)", example = "name,asc")
            @RequestParam(name = "sort", defaultValue = "name,asc")
            String sort
    ) {
        String[] sortParts = sort.split(",");
        String sortProperty = sortParts.length > 0 ? sortParts[0] : "name";
        Sort.Direction sortDirection = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortProperty));
        return tenantCampusService.getAllTenantsWithCampuses(pageable);
    }

    /**
     * Full-text search for public tenants.
     *
     * @param q search query
     * @param page page number (0-based)
     * @param size page size
     * @return page of tenant search results
     */
    @Operation(summary = "Full-text search for public tenants",
               description = "Search tenants using full-text search across multiple fields")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved search results"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/search")
    public Page<TenantSearchResponseDto> searchTenants(
            @Parameter(description = "Search query", required = true)
            @RequestParam(name = "q") String q,
            
            @Parameter(description = "Page number (0-based)")
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            
            @Parameter(description = "Page size")
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(50) int size
    ) {
        TenantSearchCriteria criteria = TenantSearchCriteria.builder()
                .q(q)
                .page(page)
                .size(size)
                .build();
                
        return tenantDiscoveryService.search(criteria);
    }

    /**
     * Get tenant by subdomain.
     *
     * @param subdomain tenant subdomain
     * @return tenant details if found
     */
    @Operation(summary = "Get tenant by subdomain",
               description = "Retrieve detailed information for a specific tenant by subdomain")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tenant"),
        @ApiResponse(responseCode = "404", description = "Tenant not found"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/subdomain/{subdomain}")
    public ResponseEntity<PublicTenantDetailDto> getTenantBySubdomain(
            @Parameter(description = "Tenant subdomain", required = true)
            @PathVariable String subdomain
    ) {
        Optional<PublicTenantDetailDto> tenant = tenantDiscoveryService.findBySubdomain(subdomain);
        return tenant.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get tenant by ID.
     *
     * @param tenantId tenant UUID
     * @return tenant details if found
     */
    @Operation(summary = "Get tenant by ID",
               description = "Retrieve detailed information for a specific tenant by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tenant"),
        @ApiResponse(responseCode = "404", description = "Tenant not found"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<PublicTenantDetailDto> getTenantById(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable UUID tenantId
    ) {
        Optional<PublicTenantDetailDto> tenant = tenantDiscoveryService.findById(tenantId);
        return tenant.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    /**
     * List tenant branches.
     *
     * @param tenantId tenant UUID
     * @return list of tenant branches
     */
    @Operation(summary = "List tenant branches (cross-schema)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved branches"),
        @ApiResponse(responseCode = "404", description = "Tenant not found"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/{tenantId}/branches")
    public List<PublicBranchDto> getTenantBranches(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable UUID tenantId
    ) {
        return tenantBranchService.listBranches(tenantId);
    }

    /**
     * List branches for a specific campus of a tenant.
     *
     * @param tenantId tenant UUID
     * @param campusId campus UUID
     * @return list of branches for the specified campus
     */
    @Operation(
        summary = "List branches for a specific campus",
        description = "Retrieve all active branches for a specific campus of a tenant"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved branches"),
        @ApiResponse(responseCode = "404", description = "Tenant or campus not found"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/{tenantId}/campus/{campusId}/branches")
    public List<PublicBranchDto> getCampusBranches(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable UUID tenantId,
            
            @Parameter(description = "Campus ID", required = true)
            @PathVariable UUID campusId
    ) {
        return tenantBranchService.listBranchesByCampus(tenantId, campusId);
    }

    /**
     * List public testimonials (featured or paginated).
     *
     * @param featured if true, return featured testimonials with limit
     * @param limit maximum number of featured testimonials
     * @param pageable pagination parameters
     * @return list of testimonials or page of testimonials
     */
    @Operation(summary = "List public testimonials (featured or paginated)",
               description = "Get testimonials - either featured testimonials with limit or paginated list")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved testimonials"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/testimonials")
    public ResponseEntity<?> getTestimonials(
            @Parameter(description = "Return featured testimonials only")
            @RequestParam(name = "featured", required = false, defaultValue = "false") boolean featured,
            
            @Parameter(description = "Maximum number of featured testimonials")
            @RequestParam(name = "limit", required = false, defaultValue = "6") @Min(1) @Max(50) int limit,
            
            Pageable pageable
    ) {
        if (featured) {
            return ResponseEntity.ok(testimonialService.getFeatured(limit));
        }
        return ResponseEntity.ok(testimonialService.getApproved(pageable));
    }

    /**
     * Get testimonials for a specific tenant.
     *
     * @param tenantId tenant UUID
     * @param pageable pagination parameters
     * @return page of testimonials for the tenant
     */
    @Operation(summary = "Get testimonials for a specific tenant",
               description = "Retrieve testimonials for a specific tenant with pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved testimonials"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/{tenantId}/testimonials")
    public Page<TestimonialResponseDto> getTenantTestimonials(
            @Parameter(description = "Tenant ID", required = true)
            @PathVariable UUID tenantId,
            
            Pageable pageable
    ) {
        return testimonialService.getByTenant(tenantId, pageable);
    }

    /**
     * Get public system information.
     *
     * @return system information
     */
    @Operation(summary = "Get public system info",
               description = "Retrieve public system information including version, status, and statistics")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved system info"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/system-info")
    public SystemInfoResponseDto systemInfo() {
        return publicContentService.getSystemInfo();
    }

    /**
     * Track anonymous public analytics event.
     *
     * @param request analytics tracking request
     * @param httpRequest HTTP request to extract client information
     */
    @Operation(summary = "Track anonymous public analytics event",
               description = "Track anonymous analytics events for public content interactions")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "202", description = "Event tracked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @PostMapping("/analytics/track")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void track(
            @Parameter(description = "Analytics tracking request", required = true)
            @Valid @RequestBody AnalyticsTrackRequestDto request,
            HttpServletRequest httpRequest
    ) {
        analyticsService.track(request, httpRequest);
    }

    /**
     * Get featured tenants for homepage.
     *
     * @param limit maximum number of featured tenants
     * @return list of featured tenants
     */
    @Operation(summary = "Get featured tenants",
               description = "Retrieve a list of featured tenants for homepage display")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved featured tenants"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/featured")
    public List<TenantSearchResponseDto> getFeaturedTenants(
            @Parameter(description = "Maximum number of featured tenants")
            @RequestParam(name = "limit", defaultValue = "6") @Min(1) @Max(20) int limit
    ) {
        return publicContentService.findFeaturedTenants(PageRequest.of(0, limit)).getContent();
    }

    /**
     * Get random tenants for variety sections.
     *
     * @param limit maximum number of random tenants
     * @return list of random tenants
     */
    @Operation(summary = "Get random tenants",
               description = "Retrieve a random selection of tenants for variety sections")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved random tenants"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/tenants/random")
    public List<TenantSearchResponseDto> getRandomTenants(
            @Parameter(description = "Maximum number of random tenants")
            @RequestParam(name = "limit", defaultValue = "6") @Min(1) @Max(20) int limit
    ) {
        return publicContentService.findRandomTenants(limit);
    }

    /**
     * Get available territories filtered by country code.
     * 
     * @param countryCode ISO country code (e.g., "CO", "MX")
     * @return list of active territories for the country
     */
    @Operation(
        summary = "Get available territories",
        description = "Retrieves active territories (departments, provinces, states) filtered by country code. No authentication required."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved territories"),
        @ApiResponse(responseCode = "400", description = "Invalid country code"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/territories")
    public ResponseEntity<Map<String, List<TerritoryDto>>> getTerritories(
            @Parameter(description = "ISO country code (e.g., CO, MX)", example = "CO")
            @RequestParam(name = "countryCode", required = false) String countryCode
    ) {
        List<Territory> territories;
        
        if (countryCode != null && !countryCode.trim().isEmpty()) {
            territories = territoryService.getTerritoriesByCountryCode(countryCode.toUpperCase());
        } else {
            territories = territoryService.getAllActiveTerritories();
        }
        
        List<TerritoryDto> territoryDtos = territories.stream()
                .map(t -> TerritoryDto.builder()
                        .code(t.getTerritoryCode())
                        .name(t.getTerritoryName())
                        .type(t.getTerritoryType())
                        .countryCode(t.getCountryCode())
                        .build())
                .toList();
        
        return ResponseEntity.ok(Map.of("territories", territoryDtos));
    }
}
