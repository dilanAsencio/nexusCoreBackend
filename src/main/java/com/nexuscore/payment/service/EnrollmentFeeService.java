package com.nexuscore.payment.service;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.payment.dto.EnrollmentFeeResponseDto;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.model.PaymentConceptAmount;
import com.nexuscore.payment.repository.PaymentConceptAmountRepository;
import com.nexuscore.payment.repository.PaymentConceptRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentFeeService {

    private final AdmissionApplicationRepository admissionRepository;
    private final PaymentConceptRepository paymentConceptRepository;
    private final PaymentConceptAmountRepository paymentConceptAmountRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public EnrollmentFeeResponseDto getEnrollmentFee(UUID admissionId, Integer academicYear) {

        UUID tenantId = TenantContext.getTenantId();
        UUID userId = SecurityUtils.getCurrentUserId();
        UserEntity currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado."));

        AdmissionApplication admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new EntityNotFoundException("La admisión no existe."));

        if (!admission.getTenantId().equals(tenantId)) {
            throw new AccessDeniedException("La admisión no pertenece al tenant actual.");
        }

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> (r.getName().equalsIgnoreCase("ADMIN") || r.getName().equalsIgnoreCase("SUPER_ADMIN")));
        if (!isAdmin && (admission.getParentUser() == null ||
                !admission.getParentUser().getId().equals(userId))) {
            throw new AccessDeniedException("No tienes permiso para consultar esta admisión.");
        }

        int year = (academicYear != null) ? academicYear : LocalDate.now().getYear();

        PaymentConcept concept = paymentConceptRepository
                .findByTenantAndAcademicYearAndIsActiveTrue(tenantId, year)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No hay concepto activo para el año académico " + year
                ));

        LocalDate today = LocalDate.now();
        boolean isVigente = (today.isEqual(concept.getPaymentFrom()) || today.isAfter(concept.getPaymentFrom()))
                && (today.isBefore(concept.getPaymentUntil()) || today.isEqual(concept.getPaymentUntil()));

        if (!isVigente) {
            throw new IllegalStateException("El concepto no está vigente actualmente.");
        }

        PaymentConceptAmount amount = paymentConceptAmountRepository
                .findByPaymentConceptAndGrade(concept, admission.getAcademicGrade())
                .orElseThrow(() -> new EntityNotFoundException("No hay monto configurado para el grado del estudiante."));

        long daysRemaining = ChronoUnit.DAYS.between(today, concept.getPaymentUntil());

        return EnrollmentFeeResponseDto.builder()
                .admissionId(admission.getId())
                .studentName(admission.getAspirantFirstName() + " " + admission.getAspirantLastName())
                .gradeName(admission.getAcademicGrade().getName())
                .academicYear(concept.getAcademicYear())
                .enrollmentFee(EnrollmentFeeResponseDto.EnrollmentFeeInfo.builder()
                        .amount(amount.getAmount())
                        .currency(amount.getCurrency())
                        .conceptName(concept.getName())
                        .paymentDeadline(concept.getPaymentUntil())
                        .isVigente(true)
                        .daysRemaining(daysRemaining)
                        .build())
                .build();
    }
}