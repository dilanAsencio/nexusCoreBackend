package com.nexuscore.publiccontent.specification;

import com.nexuscore.publiccontent.dto.search.TenantSearchCriteria;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for PublicTenantSearch dynamic queries.
 * 
 * Provides dynamic query building capabilities for public tenant search
 * using JPA Criteria API with Spring Data JPA Specifications.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@UtilityClass
public class PublicTenantSearchSpecification {

    /**
     * Main specification builder method that combines all search criteria.
     * 
     * @param criteria Search criteria containing filters and options
     * @return Combined specification for the search
     */
    public static Specification<PublicTenantSearch> buildSpecification(TenantSearchCriteria criteria) {
        log.debug("Building specification with criteria: {}", criteria);
        
        return Specification.where(isActiveAndPublic())
                .and(hasQuery(criteria.normalizedQuery()))
                .and(hasCity(criteria.normalizedCity()))
                .and(hasDepartment(criteria.normalizedDepartment()))
                .and(hasSubdomain(criteria.normalizedSubdomain()))
                .and(hasPlanType(criteria.getPlanType()))
                .and(isFeaturedOnly(criteria.getFeaturedOnly()))
                .and(hasFeaturedOrderRange(criteria.getMinFeaturedOrder(), criteria.getMaxFeaturedOrder()))
                .and(hasEnabledModules(criteria.getModules()));
    }

    /**
     * Base specification: only active and publicly visible tenants.
     * This is always applied to public searches.
     */
    public static Specification<PublicTenantSearch> isActiveAndPublic() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.and(
                criteriaBuilder.isTrue(root.get("isActive")),
                criteriaBuilder.isTrue(root.get("isPublicVisible"))
            );
        };
    }

    /**
     * Free text search specification.
     * Searches in searchText field which contains name, description, city, department, etc.
     */
    public static Specification<PublicTenantSearch> hasQuery(String searchQuery) {
        return (root, query, criteriaBuilder) -> {
            if (searchQuery == null || searchQuery.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // No filter
            }

            String likePattern = "%" + searchQuery.toLowerCase() + "%";

            // Search in multiple fields
            Predicate searchTextPredicate = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("searchText")), 
                likePattern
            );
            
            Predicate searchNamePredicate = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("searchName")), 
                likePattern
            );
            
            Predicate cityPredicate = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("city")), 
                likePattern
            );
            
            Predicate departmentPredicate = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("department")), 
                likePattern
            );
            
            Predicate descriptionPredicate = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("publicDescription")), 
                likePattern
            );

            // Combine all search predicates with OR
            return criteriaBuilder.or(
                searchTextPredicate,
                searchNamePredicate,
                cityPredicate,
                departmentPredicate,
                descriptionPredicate
            );
        };
    }

    /**
     * Exact city filter specification.
     */
    public static Specification<PublicTenantSearch> hasCity(String city) {
        return (root, query, criteriaBuilder) -> {
            if (city == null || city.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                criteriaBuilder.lower(root.get("city")), 
                city.toLowerCase()
            );
        };
    }

    /**
     * Exact department filter specification.
     */
    public static Specification<PublicTenantSearch> hasDepartment(String department) {
        return (root, query, criteriaBuilder) -> {
            if (department == null || department.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                criteriaBuilder.lower(root.get("department")), 
                department.toLowerCase()
            );
        };
    }

    /**
     * Exact subdomain filter specification.
     */
    public static Specification<PublicTenantSearch> hasSubdomain(String subdomain) {
        return (root, query, criteriaBuilder) -> {
            if (subdomain == null || subdomain.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                criteriaBuilder.lower(root.get("subdomain")), 
                subdomain.toLowerCase()
            );
        };
    }

    /**
     * Plan type filter specification.
     */
    public static Specification<PublicTenantSearch> hasPlanType(String planType) {
        return (root, query, criteriaBuilder) -> {
            if (planType == null || planType.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("planType"), planType);
        };
    }

    /**
     * Featured only filter specification.
     */
    public static Specification<PublicTenantSearch> isFeaturedOnly(Boolean featuredOnly) {
        return (root, query, criteriaBuilder) -> {
            if (featuredOnly == null || !featuredOnly) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.isTrue(root.get("isFeatured"));
        };
    }

    /**
     * Featured order range filter specification.
     */
    public static Specification<PublicTenantSearch> hasFeaturedOrderRange(Integer minOrder, Integer maxOrder) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (minOrder != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("featuredOrder"), minOrder));
            }

            if (maxOrder != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("featuredOrder"), maxOrder));
            }

            if (predicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Enabled modules filter specification.
     * Checks if tenant has specific modules enabled in moduleConfigs JSONB field.
     */
    public static Specification<PublicTenantSearch> hasEnabledModules(List<String> moduleList) {
        return (root, query, criteriaBuilder) -> {
            if (moduleList == null || moduleList.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            List<Predicate> modulePredicates = new ArrayList<>();

            for (String module : moduleList) {
                if (module != null && !module.trim().isEmpty()) {
                    // PostgreSQL JSONB query: module_configs ? 'module_name'
                    // This checks if the JSON object has the key 'module_name'
                    Predicate moduleExists = criteriaBuilder.isTrue(
                        criteriaBuilder.function(
                            "jsonb_exists",
                            Boolean.class,
                            root.get("moduleConfigs"),
                            criteriaBuilder.literal(module.trim())
                        )
                    );
                    modulePredicates.add(moduleExists);
                }
            }

            if (modulePredicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            // All modules must be present (AND)
            return criteriaBuilder.and(modulePredicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Location-based search specification.
     * Searches in both city and department with partial matching.
     */
    public static Specification<PublicTenantSearch> hasLocationSearch(String location) {
        return (root, query, criteriaBuilder) -> {
            if (location == null || location.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String likePattern = "%" + location.toLowerCase() + "%";

            Predicate cityMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("city")), 
                likePattern
            );
            
            Predicate departmentMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("department")), 
                likePattern
            );
            
            Predicate addressMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("addressSummary")), 
                likePattern
            );

            return criteriaBuilder.or(cityMatch, departmentMatch, addressMatch);
        };
    }

    /**
     * Contact information available specification.
     * Filters tenants that have email or phone contact information.
     */
    public static Specification<PublicTenantSearch> hasContactInfo() {
        return (root, query, criteriaBuilder) -> {
            Predicate hasEmail = criteriaBuilder.isNotNull(root.get("contactEmail"));
            Predicate hasPhone = criteriaBuilder.isNotNull(root.get("contactPhone"));
            
            return criteriaBuilder.or(hasEmail, hasPhone);
        };
    }

    /**
     * Complete information specification.
     * Filters tenants that have all key information fields populated.
     */
    public static Specification<PublicTenantSearch> hasCompleteInfo() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.and(
                criteriaBuilder.isNotNull(root.get("publicDescription")),
                criteriaBuilder.isNotNull(root.get("logoUrl")),
                criteriaBuilder.isNotNull(root.get("contactEmail")),
                criteriaBuilder.isNotNull(root.get("city"))
            );
        };
    }

    /**
     * Has logo specification.
     */
    public static Specification<PublicTenantSearch> hasLogo() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNotNull(root.get("logoUrl"));
        };
    }

    /**
     * Has website specification.
     */
    public static Specification<PublicTenantSearch> hasWebsite() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNotNull(root.get("websiteUrl"));
        };
    }

    /**
     * Name-only search specification.
     * Searches only in the searchName field.
     */
    public static Specification<PublicTenantSearch> hasNameSearch(String nameQuery) {
        return (root, query, criteriaBuilder) -> {
            if (nameQuery == null || nameQuery.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String likePattern = "%" + nameQuery.toLowerCase() + "%";
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("searchName")), 
                likePattern
            );
        };
    }

    /**
     * Description-only search specification.
     * Searches only in the publicDescription field.
     */
    public static Specification<PublicTenantSearch> hasDescriptionSearch(String descQuery) {
        return (root, query, criteriaBuilder) -> {
            if (descQuery == null || descQuery.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String likePattern = "%" + descQuery.toLowerCase() + "%";
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("publicDescription")), 
                likePattern
            );
        };
    }

    /**
     * Premium tenants specification (Gold plan).
     */
    public static Specification<PublicTenantSearch> isPremium() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("planType"), "Oro");
        };
    }

    /**
     * Search with relevance scoring specification.
     * Orders results by match quality - exact matches first, then partial matches.
     */
    public static Specification<PublicTenantSearch> hasQueryWithRelevance(String searchQuery) {
        return (root, query, criteriaBuilder) -> {
            if (searchQuery == null || searchQuery.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String exactPattern = searchQuery.toLowerCase();
            String likePattern = "%" + exactPattern + "%";
            String startsWithPattern = exactPattern + "%";

            // Create conditions for different match types
            Predicate exactNameMatch = criteriaBuilder.equal(
                criteriaBuilder.lower(root.get("searchName")), 
                exactPattern
            );
            
            Predicate startsWithMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("searchName")), 
                startsWithPattern
            );
            
            Predicate containsMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("searchText")), 
                likePattern
            );

            // Any match qualifies for inclusion
            Predicate anyMatch = criteriaBuilder.or(
                exactNameMatch,
                startsWithMatch,
                containsMatch
            );

            // Add ordering for relevance (this would be handled in service layer)
            // Here we just return the filter condition
            return anyMatch;
        };
    }

    /**
     * Multiple plan types specification.
     */
    public static Specification<PublicTenantSearch> hasPlanTypes(List<String> planTypes) {
        return (root, query, criteriaBuilder) -> {
            if (planTypes == null || planTypes.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return root.get("planType").in(planTypes);
        };
    }

    /**
     * Advanced combined specification builder.
     * Builds complex queries with multiple conditions and optional filters.
     */
    public static Specification<PublicTenantSearch> buildAdvancedSpecification(TenantSearchCriteria criteria) {
        log.debug("Building advanced specification with criteria: {}", criteria);
        
        Specification<PublicTenantSearch> spec = isActiveAndPublic();

        // Add query-based search
        String query = criteria.normalizedQuery();
        if (query != null && !query.isEmpty()) {
            spec = spec.and(hasQueryWithRelevance(query));
        }

        // Add location filters
        String city = criteria.normalizedCity();
        if (city != null && !city.isEmpty()) {
            spec = spec.and(hasCity(city));
        }

        String department = criteria.normalizedDepartment();
        if (department != null && !department.isEmpty()) {
            spec = spec.and(hasDepartment(department));
        }

        // Add subdomain filter
        String subdomain = criteria.normalizedSubdomain();
        if (subdomain != null && !subdomain.isEmpty()) {
            spec = spec.and(hasSubdomain(subdomain));
        }

        // Add plan filter
        if (criteria.getPlanType() != null && !criteria.getPlanType().trim().isEmpty()) {
            spec = spec.and(hasPlanType(criteria.getPlanType()));
        }

        // Add featured filter
        if (Boolean.TRUE.equals(criteria.getFeaturedOnly())) {
            spec = spec.and(isFeaturedOnly(true));
        }

        // Add featured order range
        if (criteria.getMinFeaturedOrder() != null || criteria.getMaxFeaturedOrder() != null) {
            spec = spec.and(hasFeaturedOrderRange(criteria.getMinFeaturedOrder(), criteria.getMaxFeaturedOrder()));
        }

        // Add module filters
        if (criteria.getModules() != null && !criteria.getModules().isEmpty()) {
            spec = spec.and(hasEnabledModules(criteria.getModules()));
        }

        return spec;
    }

    /**
     * Quick search specification for simple queries.
     * Optimized for basic name and location searches.
     */
    public static Specification<PublicTenantSearch> buildQuickSearch(String query) {
        return isActiveAndPublic().and(hasQuery(query));
    }

    /**
     * Geographic search specification.
     * Combines city, department, and address-based searching.
     */
    public static Specification<PublicTenantSearch> buildGeographicSearch(String location) {
        return isActiveAndPublic().and(hasLocationSearch(location));
    }

    /**
     * Quality filter specification.
     * Filters for tenants with complete information.
     */
    public static Specification<PublicTenantSearch> buildQualityFilter() {
        return isActiveAndPublic()
                .and(hasCompleteInfo())
                .and(hasContactInfo());
    }
}
