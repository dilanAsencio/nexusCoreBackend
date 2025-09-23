package com.nexuscore.publiccontent.dto.search;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * Search criteria DTO for public tenant directory.
 * 
 * Provides comprehensive filtering and pagination options for searching
 * educational institutions in the public directory.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Search criteria for public educational institutions directory.")
public class TenantSearchCriteria {

    // --------- FREE TEXT / MATCH ----------
    
    /**
     * Free text search query for name, subdomain, city, department, tags, etc.
     */
    @Schema(description = "Free text to search by name, subdomain, city, department, tags, etc.")
    @Size(max = 100)
    private String q;

    // --------- DIRECT FILTERS ----------
    
    /**
     * Filter by exact city (case-insensitive).
     */
    @Schema(description = "Filter by exact city (case-insensitive).")
    @Size(max = 60)
    private String city;

    /**
     * Filter by department/state (case-insensitive).
     */
    @Schema(description = "Filter by department/state (case-insensitive).")
    @Size(max = 60)
    private String department;

    /**
     * Filter by exact subdomain.
     */
    @Schema(description = "Filter by exact subdomain.")
    @Size(max = 100)
    private String subdomain;

    /**
     * Filter by plan type (FREE|BASIC|PRO|ENTERPRISE, etc.).
     */
    @Schema(description = "Filter by plan type (FREE|BASIC|PRO|ENTERPRISE, etc.).")
    @Size(max = 20)
    private String planType;

    /**
     * Only active tenants. Default: true.
     */
    @Schema(description = "Only active tenants. Default: true.")
    private Boolean active;

    /**
     * Only publicly visible tenants. Default: true.
     */
    @Schema(description = "Only publicly visible tenants. Default: true.")
    private Boolean publicVisible;

    /**
     * Only featured tenants.
     */
    @Schema(description = "Only featured tenants.")
    private Boolean featuredOnly;

    /**
     * Filter for tenants with contact information.
     */
    @Schema(description = "Filter for tenants with contact information.")
    private Boolean hasContactInfo;

    /**
     * Minimum featured order (featured_order >= min).
     */
    @Schema(description = "Minimum featured order (featured_order >= min).")
    private Integer minFeaturedOrder;

    /**
     * Maximum featured order (featured_order <= max).
     */
    @Schema(description = "Maximum featured order (featured_order <= max).")
    private Integer maxFeaturedOrder;

    /**
     * Filter by enabled module codes (e.g., ACCESS_CONTROL, ADMISSIONS).
     */
    @Schema(description = "Filter by enabled module codes (e.g., ACCESS_CONTROL, ADMISSIONS).")
    private List<String> modules;

    // --------- PAGINATION ----------
    
    /**
     * Page number (0-based). Default: 0.
     */
    @Schema(description = "Page number (0-based). Default: 0.")
    @Min(0)
    private Integer page;

    /**
     * Page size. Default: 12. Maximum: 50.
     */
    @Schema(description = "Page size. Default: 12. Maximum: 50.")
    @Min(1) @Max(50)
    private Integer size;

    // --------- SORTING ----------
    
    /**
     * Sort field. Default: FEATURED_FIRST (internal).
     * Allowed: displayName, city, department, featuredOrder, createdAt, updatedAt, relevance
     */
    @Schema(
        description = "Sort field. Default: FEATURED_FIRST (internal). " +
            "Allowed: displayName, city, department, featuredOrder, createdAt, updatedAt, relevance",
        allowableValues = {"FEATURED_FIRST", "displayName", "city", "department", "featuredOrder", "createdAt", "updatedAt", "relevance"}
    )
    private String sortBy;

    /**
     * Sort direction (asc|desc). Default: asc.
     */
    @Schema(
        description = "Sort direction (asc|desc). Default: asc.",
        allowableValues = {"asc", "desc"}
    )
    @Pattern(regexp = "asc|desc", message = "sortDir must be 'asc' or 'desc'")
    private String sortDir;

    // --------- HELPER METHODS ----------
    
    /**
     * Converts search criteria to Spring Data Pageable object.
     * 
     * @return Pageable object with pagination and sorting configured
     */
    public Pageable toPageable() {
        int p = page != null ? page : 0;
        int s = size != null ? Math.min(Math.max(size, 1), 50) : 12;

        Sort sort = buildSort();
        return PageRequest.of(p, s, sort);
    }

    /**
     * Builds Sort object based on sortBy and sortDir fields.
     * 
     * @return Sort object configured for the search
     */
    private Sort buildSort() {
        String by = (sortBy == null || sortBy.isBlank()) ? "FEATURED_FIRST" : sortBy;
        String dir = (sortDir == null || sortDir.isBlank()) ? "asc" : sortDir.toLowerCase();

        if ("FEATURED_FIRST".equalsIgnoreCase(by) || "relevance".equalsIgnoreCase(by)) {
            return Sort.by(
                Sort.Order.desc("isFeatured"),
                Sort.Order.asc("featuredOrder"),
                Sort.Order.asc("searchName")
            );
        }

        // Mapear alias permitidos a campos REALES de PublicTenantSearch
        String mapped;
        switch (by) {
            case "displayName" -> mapped = "searchName";
            case "city" -> mapped = "city";
            case "department" -> mapped = "department";
            case "featuredOrder" -> mapped = "featuredOrder";
            case "createdAt" -> mapped = "createdAt";
            case "updatedAt" -> mapped = "lastUpdated";
            default -> {
                return Sort.by(
                    Sort.Order.desc("isFeatured"),
                    Sort.Order.asc("featuredOrder"),
                    Sort.Order.asc("searchName")
                );
            }
        }

        return "desc".equals(dir) ? Sort.by(mapped).descending() : Sort.by(mapped).ascending();
    }

    // --------- NORMALIZATION METHODS ----------
    
    /**
     * Returns normalized query string (trimmed).
     * 
     * @return trimmed query string or null
     */
    public String normalizedQuery() {
        return q == null ? null : q.trim();
    }

    /**
     * Returns normalized city string (trimmed).
     * 
     * @return trimmed city string or null
     */
    public String normalizedCity() {
        return city == null ? null : city.trim();
    }

    /**
     * Returns normalized department string (trimmed).
     * 
     * @return trimmed department string or null
     */
    public String normalizedDepartment() {
        return department == null ? null : department.trim();
    }

    /**
     * Returns normalized subdomain string (trimmed and lowercased).
     * 
     * @return normalized subdomain string or null
     */
    public String normalizedSubdomain() {
        return subdomain == null ? null : subdomain.trim().toLowerCase();
    }

    /**
     * Returns active filter value or default (true).
     * 
     * @return active filter value, defaulting to true
     */
    public Boolean activeOrDefault() {
        return active != null ? active : Boolean.TRUE;
    }

    /**
     * Returns public visible filter value or default (true).
     * 
     * @return public visible filter value, defaulting to true
     */
    public Boolean publicVisibleOrDefault() {
        return publicVisible != null ? publicVisible : Boolean.TRUE;
    }
}
