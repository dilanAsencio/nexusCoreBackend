package com.nexuscore.common.specification;

import com.nexuscore.common.model.Image;
import jakarta.persistence.criteria.JoinType;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

/**
 * JPA Specifications for Image dynamic queries.
 * 
 * Provides dynamic query building capabilities for image filtering
 * using JPA Criteria API with Spring Data JPA Specifications.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@UtilityClass
public class ImageSpecifications {

    /**
     * Base specification: only active images with valid status.
     * This filter should be applied to all image queries for security.
     * Validates both is_active = true and status.deletedAt IS NULL.
     */
    public static Specification<Image> isActiveAndValidStatus() {
        return (root, query, criteriaBuilder) -> {
            // Join with status entity to check deletedAt
            var statusJoin = root.join("status", JoinType.LEFT);
            
            // isActive = true AND (status IS NULL OR status.deletedAt IS NULL)
            return criteriaBuilder.and(
                criteriaBuilder.isTrue(root.get("isActive")),
                criteriaBuilder.or(
                    criteriaBuilder.isNull(root.get("status")),
                    criteriaBuilder.isNull(statusJoin.get("deletedAt"))
                )
            );
        };
    }

    /**
     * Tenant filter specification.
     * Filters images by tenant ID (always required).
     */
    public static Specification<Image> hasTenantId(UUID tenantId) {
        return (root, query, criteriaBuilder) -> {
            if (tenantId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("tenantId"), tenantId);
        };
    }

    /**
     * Category filter specification.
     * Filters images by category ID (optional).
     */
    public static Specification<Image> hasCategoryId(UUID categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("categoryId"), categoryId);
        };
    }

    /**
     * Entity type filter specification.
     * Filters images by entity type ID (optional).
     */
    public static Specification<Image> hasEntityTypeId(UUID entityTypeId) {
        return (root, query, criteriaBuilder) -> {
            if (entityTypeId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("entityTypeId"), entityTypeId);
        };
    }

    /**
     * Entity ID filter specification.
     * Filters images by entity ID (optional).
     */
    public static Specification<Image> hasEntityId(UUID entityId) {
        return (root, query, criteriaBuilder) -> {
            if (entityId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("entityId"), entityId);
        };
    }

    /**
     * Main specification builder method that combines all search criteria.
     * 
     * @param tenantId Tenant ID (required)
     * @param categoryId Category ID (optional)
     * @param entityTypeId Entity type ID (optional)
     * @param entityId Entity ID (optional)
     * @return Combined specification for the search
     */
    public static Specification<Image> buildSpecification(
            UUID tenantId,
            UUID categoryId,
            UUID entityTypeId,
            UUID entityId) {
        return Specification.where(isActiveAndValidStatus())
                .and(hasTenantId(tenantId))
                .and(hasCategoryId(categoryId))
                .and(hasEntityTypeId(entityTypeId))
                .and(hasEntityId(entityId));
    }
}

