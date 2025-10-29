package com.nexuscore.payment.repository;

import com.nexuscore.payment.model.PaymentConcept;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface PaymentConceptRepository extends JpaRepository<PaymentConcept, UUID>, JpaSpecificationExecutor<PaymentConcept> {
    Optional<PaymentConcept> findByTenantAndAcademicYearAndIsActiveTrue(UUID tenant, Integer academicYear);
}
