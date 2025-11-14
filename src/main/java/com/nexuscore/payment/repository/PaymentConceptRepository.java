package com.nexuscore.payment.repository;

import com.nexuscore.payment.model.PaymentConcept;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PaymentConceptRepository extends JpaRepository<PaymentConcept, UUID>, JpaSpecificationExecutor<PaymentConcept> {
    Optional<PaymentConcept> findByTenantAndAcademicYearAndIsActiveTrue(UUID tenant, Integer academicYear);

    Optional<PaymentConcept> findByIdAndTenant(UUID id, UUID tenantId);

    @Query("SELECT pc FROM PaymentConcept pc LEFT JOIN FETCH pc.amounts pca WHERE pca.id = :id AND pc.tenant = :tenantId")
    Optional<PaymentConcept> findByIdAndTenantWithAmounts(@Param("id") UUID id, @Param("tenantId") UUID tenantId);

    Optional<PaymentConcept> findByTenantAndAcademicYearAndIsActiveTrueAndIdNot(UUID tenantId, Integer academicYear, UUID id);
}
