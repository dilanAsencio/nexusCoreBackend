package com.nexuscore.admission.specification;

import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.common.model.StatusEntity;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PreRegistrationSpecifications {

    public static Specification<PreRegistration> filterBy(
            StatusEntity status,
            UUID campusId,
            OffsetDateTime dateFrom,
            OffsetDateTime dateTo,
            String name,
            String document,
            String email,
            String phone
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null && status.getId() != null) {
                predicates.add(cb.equal(root.get("status").get("id"), status.getId()));
            }

            if (campusId != null) {
                predicates.add(cb.equal(root.get("campus").get("id"), campusId));
            }

            if (dateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), dateFrom));
            }
            if (dateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), dateTo));
            }

            var parent = root.join("parent", JoinType.LEFT);

            if (name != null && !name.isBlank()) {
                var similarity = cb.function(
                        "similarity", Double.class,
                        cb.lower(parent.get("fullName")),
                        cb.literal(name.trim().toLowerCase())
                );
                predicates.add(cb.greaterThan(similarity, 0.3));
            }

            if (document != null && !document.isBlank()) {
                predicates.add(cb.equal(parent.get("documentNumber"), document));
            }

            if (email != null && !email.isBlank()) {
                predicates.add(cb.like(cb.lower(parent.get("email")), "%" + email.toLowerCase() + "%"));
            }

            if (phone != null && !phone.isBlank()) {
                predicates.add(cb.like(parent.get("phone"), "%" + phone + "%"));
            }

            predicates.add(cb.isNull(root.get("deletedAt")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
