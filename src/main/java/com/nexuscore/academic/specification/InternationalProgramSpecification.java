package com.nexuscore.academic.specification;

import com.nexuscore.academic.model.InternationalProgram;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA Specifications for InternationalProgram dynamic queries.
 * Provides reusable building blocks for dynamic query construction.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
public class InternationalProgramSpecification {

    /**
     * Builds a dynamic specification for filtering international programs.
     * All filters are optional except tenantId which is required.
     *
     * @param tenantId           Required - Tenant ID for multi-tenant isolation
     * @param campusId           Optional - Filter by campus
     * @param programTypeId      Optional - Filter by program type
     * @param certificationLevelId Optional - Filter by certification level
     * @param isActive           Optional - Filter by active status
     * @param isVisiblePublic    Optional - Filter by public visibility
     * @param programName        Optional - Partial search by program name (case-insensitive)
     * @return Specification with all applied filters
     */
    public static Specification<InternationalProgram> filterBy(
            UUID tenantId,
            UUID campusId,
            UUID programTypeId,
            UUID certificationLevelId,
            Boolean isActive,
            Boolean isVisiblePublic,
            String programName
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Required: tenant isolation
            predicates.add(cb.equal(root.get("tenantId"), tenantId));

            // Optional: filter by campus
            if (campusId != null) {
                predicates.add(cb.equal(root.get("campusId"), campusId));
            }

            // Optional: filter by program type
            if (programTypeId != null) {
                predicates.add(cb.equal(root.get("programTypeId"), programTypeId));
            }

            // Optional: filter by certification level
            if (certificationLevelId != null) {
                predicates.add(cb.equal(root.get("certificationLevelId"), certificationLevelId));
            }

            // Optional: filter by active status
            if (isActive != null) {
                predicates.add(cb.equal(root.get("isActive"), isActive));
            }

            // Optional: filter by public visibility
            if (isVisiblePublic != null) {
                predicates.add(cb.equal(root.get("isVisiblePublic"), isVisiblePublic));
            }

            // Optional: partial search by program name (case-insensitive)
            if (programName != null && !programName.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("programName")),
                        "%" + programName.trim().toLowerCase() + "%"
                ));
            }

            // Exclude soft-deleted records
            predicates.add(cb.isNull(root.get("deletedAt")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Base specification: only active programs for a tenant.
     */
    public static Specification<InternationalProgram> isActiveForTenant(UUID tenantId) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("tenantId"), tenantId),
                cb.isTrue(root.get("isActive")),
                cb.isNull(root.get("deletedAt"))
        );
    }

    /**
     * Specification for publicly visible and active programs.
     */
    public static Specification<InternationalProgram> isPublicAndActive(UUID tenantId) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("tenantId"), tenantId),
                cb.isTrue(root.get("isActive")),
                cb.isTrue(root.get("isVisiblePublic")),
                cb.isNull(root.get("deletedAt"))
        );
    }

    /**
     * Specification for programs by campus.
     */
    public static Specification<InternationalProgram> byCampus(UUID campusId) {
        return (root, query, cb) -> cb.equal(root.get("campusId"), campusId);
    }

    /**
     * Specification for programs by program type.
     */
    public static Specification<InternationalProgram> byProgramType(UUID programTypeId) {
        return (root, query, cb) -> cb.equal(root.get("programTypeId"), programTypeId);
    }

    /**
     * Specification for programs by certification level.
     */
    public static Specification<InternationalProgram> byCertificationLevel(UUID certificationLevelId) {
        return (root, query, cb) -> cb.equal(root.get("certificationLevelId"), certificationLevelId);
    }
}

