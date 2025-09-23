package com.nexuscore.publiccontent.repository.specification;

import org.springframework.data.jpa.domain.Specification;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic PublicTenantSearch queries.
 * 
 * Enables complex filtering combinations for tenant search operations.
 * All specifications automatically include public and active filters.
 * Provides reusable building blocks for dynamic query construction.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class PublicTenantSearchSpecification {

    /**
     * Base specification - only public and active tenants.
     * This filter should be applied to all public queries for security.
     */
    public static Specification<PublicTenantSearch> isPublicAndActive() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.isTrue(root.get("isActive")),
                criteriaBuilder.isTrue(root.get("isPublicVisible")));
    }

    /**
     * Search specification - full text search in name, description, city,
     * department.
     * Performs case-insensitive LIKE search across multiple fields.
     */
    public static Specification<PublicTenantSearch> hasQuery(String searchQuery) {
        return (root, query, criteriaBuilder) -> {
            if (searchQuery == null || searchQuery.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String likePattern = "%" + searchQuery.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("searchName")),
                            likePattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("publicDescription")),
                            likePattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("city")),
                            likePattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("department")),
                            likePattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("searchText")),
                            likePattern));
        };
    }

    /**
     * City filter specification.
     * Performs exact case-insensitive match on city field.
     */
    public static Specification<PublicTenantSearch> inCity(String city) {
        return (root, query, criteriaBuilder) -> {
            if (city == null || city.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("city")),
                    city.toLowerCase());
        };
    }

    /**
     * Department filter specification.
     * Performs exact case-insensitive match on department field.
     */
    public static Specification<PublicTenantSearch> inDepartment(String department) {
        return (root, query, criteriaBuilder) -> {
            if (department == null || department.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("department")),
                    department.toLowerCase());
        };
    }

    /**
     * Featured filter specification.
     * Filters tenants based on featured status.
     */
    public static Specification<PublicTenantSearch> isFeatured(Boolean featured) {
        return (root, query, criteriaBuilder) -> {
            if (featured == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("isFeatured"), featured);
        };
    }

    /**
     * Plan type filter specification.
     * Filters tenants by subscription plan type.
     */
    public static Specification<PublicTenantSearch> hasPlan(String planType) {
        return (root, query, criteriaBuilder) -> {
            if (planType == null || planType.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("planType"), planType);
        };
    }

    /**
     * Multiple cities filter specification.
     * Filters tenants that belong to any of the specified cities.
     */
    public static Specification<PublicTenantSearch> inCities(List<String> cities) {
        return (root, query, criteriaBuilder) -> {
            if (cities == null || cities.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            List<String> lowerCaseCities = cities.stream()
                    .map(String::toLowerCase)
                    .toList();

            return criteriaBuilder.lower(root.get("city")).in(lowerCaseCities);
        };
    }

    /**
     * Multiple departments filter specification.
     * Filters tenants that belong to any of the specified departments.
     */
    public static Specification<PublicTenantSearch> inDepartments(List<String> departments) {
        return (root, query, criteriaBuilder) -> {
            if (departments == null || departments.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            List<String> lowerCaseDepartments = departments.stream()
                    .map(String::toLowerCase)
                    .toList();

            return criteriaBuilder.lower(root.get("department")).in(lowerCaseDepartments);
        };
    }

    /**
     * Has complete contact info specification.
     * Filters tenants that have either email or phone contact information.
     */
    public static Specification<PublicTenantSearch> hasContactInfo() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.isNotNull(root.get("contactEmail")),
                criteriaBuilder.isNotNull(root.get("contactPhone")));
    }

    /**
     * Has logo specification.
     * Filters tenants that have a logo URL configured.
     */
    public static Specification<PublicTenantSearch> hasLogo() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(root.get("logoUrl"));
    }

    /**
     * Has website specification.
     * Filters tenants that have a website URL configured.
     */
    public static Specification<PublicTenantSearch> hasWebsite() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(root.get("websiteUrl"));
    }

    /**
     * Name starts with specification (for autocomplete).
     * Filters tenants whose name starts with the given prefix.
     */
    public static Specification<PublicTenantSearch> nameStartsWith(String prefix) {
        return (root, query, criteriaBuilder) -> {
            if (prefix == null || prefix.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("searchName")),
                    prefix.toLowerCase() + "%");
        };
    }

    /**
     * Combined specification builder for complex queries.
     * Builds a specification combining multiple filters for common use cases.
     */
    public static Specification<PublicTenantSearch> buildCombinedSpecification(
            String searchQuery,
            String city,
            String department,
            String planType,
            Boolean onlyFeatured,
            Boolean requireContactInfo,
            Boolean requireLogo,
            Boolean requireWebsite) {

        Specification<PublicTenantSearch> spec = isPublicAndActive();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            spec = spec.and(hasQuery(searchQuery));
        }

        if (city != null && !city.trim().isEmpty()) {
            spec = spec.and(inCity(city));
        }

        if (department != null && !department.trim().isEmpty()) {
            spec = spec.and(inDepartment(department));
        }

        if (planType != null && !planType.trim().isEmpty()) {
            spec = spec.and(hasPlan(planType));
        }

        if (Boolean.TRUE.equals(onlyFeatured)) {
            spec = spec.and(isFeatured(true));
        }

        if (Boolean.TRUE.equals(requireContactInfo)) {
            spec = spec.and(hasContactInfo());
        }

        if (Boolean.TRUE.equals(requireLogo)) {
            spec = spec.and(hasLogo());
        }

        if (Boolean.TRUE.equals(requireWebsite)) {
            spec = spec.and(hasWebsite());
        }

        return spec;
    }

    /**
     * Advanced search specification with multiple criteria.
     * Provides fine-grained control over complex filtering scenarios.
     */
    public static Specification<PublicTenantSearch> advancedSearch(
            String query,
            List<String> cities,
            List<String> departments,
            List<String> planTypes,
            Boolean featured) {

        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.isTrue(root.get("isActive")));
            predicates.add(criteriaBuilder.isTrue(root.get("isPublicVisible")));

            if (query != null && !query.trim().isEmpty()) {
                String likePattern = "%" + query.toLowerCase() + "%";
                Predicate searchPredicate = criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("searchName")), likePattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("publicDescription")), likePattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("searchText")), likePattern));
                predicates.add(searchPredicate);
            }

            if (cities != null && !cities.isEmpty()) {
                List<String> lowerCaseCities = cities.stream().map(String::toLowerCase).toList();
                predicates.add(criteriaBuilder.lower(root.get("city")).in(lowerCaseCities));
            }

            if (departments != null && !departments.isEmpty()) {
                List<String> lowerCaseDepartments = departments.stream().map(String::toLowerCase).toList();
                predicates.add(criteriaBuilder.lower(root.get("department")).in(lowerCaseDepartments));
            }

            if (planTypes != null && !planTypes.isEmpty()) {
                predicates.add(root.get("planType").in(planTypes));
            }

            if (Boolean.TRUE.equals(featured)) {
                predicates.add(criteriaBuilder.isTrue(root.get("isFeatured")));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
