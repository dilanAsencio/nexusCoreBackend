package com.nexuscore.payment.repository;

import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.model.PaymentConceptAmount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PaymentConceptAmountRepository extends JpaRepository<PaymentConceptAmount, UUID> {

    Optional<PaymentConceptAmount> findByPaymentConceptAndGrade(PaymentConcept paymentConcept, AcademicGrade grade);

    Page<PaymentConceptAmount> findAll(Specification<PaymentConceptAmount> spec, Pageable pageable);

    /**
     * Busca un Amount por ID y carga eficientemente las relaciones
     * necesarias para el toResponseDto.
     */
    @Query("SELECT pca FROM PaymentConceptAmount pca " +
            "JOIN FETCH pca.paymentConcept pc " +
            "LEFT JOIN FETCH pc.paymentPurpose " +
            "LEFT JOIN FETCH pca.grade " +
            "LEFT JOIN FETCH pca.campus " +
            "LEFT JOIN FETCH pca.campusBranch " +
            "LEFT JOIN FETCH pca.status " +
            "WHERE pca.id = :id")
    Optional<PaymentConceptAmount> findByIdWithDetails(@Param("id") UUID id);

    Optional<PaymentConceptAmount> findByPaymentConceptIdAndGradeIdAndCampusIdAndCampusBranchId(
            UUID conceptId, UUID gradeId, UUID campusId, UUID campusBranchId);

    Optional<PaymentConceptAmount> findByGradeIdAndCampusIdAndCampusBranchId(UUID gradeId, UUID campusId, UUID campusBranchId);
}
