package com.nexuscore.payment.repository;

import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.model.PaymentConceptAmount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentConceptAmountRepository extends JpaRepository<PaymentConceptAmount, UUID> {

    Optional<PaymentConceptAmount> findByPaymentConceptAndGrade(PaymentConcept paymentConcept, AcademicGrade grade);
}
