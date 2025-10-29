package com.nexuscore.payment.service;

import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.repository.AcademicGradeRepository;
import com.nexuscore.admission.dto.PaymentConceptRequestDTO;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.payment.dto.PaymentConceptListResponseDto;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.model.PaymentConceptAmount;
import com.nexuscore.payment.repository.PaymentConceptAmountRepository;
import com.nexuscore.payment.repository.PaymentConceptRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.model.PaymentPurposeDict;
import com.nexuscore.common.repository.PaymentPurposeDictRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PaymentConceptService {

    private final PaymentConceptRepository paymentConceptRepository;
    private final PaymentConceptAmountRepository paymentConceptAmountRepository;
    private final AcademicGradeRepository academicGradeRepository;
    private final PaymentPurposeDictRepository paymentPurposeDictRepository;
    private final UserRepository userRepository;

    @Transactional
    public PaymentConcept createConcept(PaymentConceptRequestDTO dto) {

        UUID tenantId = TenantContext.getTenantId();
        UUID userId = SecurityUtils.getCurrentUserId();

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado."));

        paymentConceptRepository.findByTenantAndAcademicYearAndIsActiveTrue(tenantId, dto.getAcademicYear())
                .ifPresent(prev -> {
                    throw new IllegalStateException("Ya existe un concepto de pago activo para el año académico " + dto.getAcademicYear());
                });

        PaymentPurposeDict paymentPurpose = paymentPurposeDictRepository.findById(dto.getPaymentPurposeId())
                .orElseThrow(() -> new EntityNotFoundException("Propósito de pago no encontrado."));

        PaymentConcept concept = PaymentConcept.builder()
                .tenant(tenantId)
                .name(dto.getName())
                .paymentPurpose(paymentPurpose)
                .academicYear(dto.getAcademicYear())
                .paymentFrom(dto.getPaymentFrom())
                .paymentUntil(dto.getPaymentUntil())
                .isActive(dto.isActive())
                .createdBy(user)
                .createdAt(OffsetDateTime.now())
                .build();

        concept = paymentConceptRepository.save(concept);

        PaymentConcept finalConcept = concept;
        List<PaymentConceptAmount> amounts = dto.getAmounts().stream()
                .map(a -> {
                    AcademicGrade grade = academicGradeRepository.findByIdAndTenantId(a.getGradeId(), tenantId)
                            .orElseThrow(() -> new EntityNotFoundException("Grado no encontrado o no pertenece al tenant."));
                    return PaymentConceptAmount.builder()
                            .paymentConcept(finalConcept)
                            .grade(grade)
                            .amount(a.getAmount())
                            .currency(a.getCurrency())
                            .build();
                })
                .collect(Collectors.toList());

        paymentConceptAmountRepository.saveAll(amounts);
        concept.setAmounts(amounts);

        return concept;
    }

    @Transactional(readOnly = true)
    public SimplePageResponse<PaymentConceptListResponseDto> findAllForAdmin(
            Integer academicYear,
            Boolean isActive,
            Boolean isVigente,
            Pageable pageable
    ) {
        UUID tenantId = TenantContext.getTenantId();

        Specification<PaymentConcept> spec = (root, query, cb) -> {
            Predicate predicate = cb.equal(root.get("tenant"), tenantId);

            if (academicYear != null)
                predicate = cb.and(predicate, cb.equal(root.get("academicYear"), academicYear));

            if (isActive != null)
                predicate = cb.and(predicate, cb.equal(root.get("isActive"), isActive));

            if (Boolean.TRUE.equals(isVigente)) {
                LocalDate today = LocalDate.now();
                predicate = cb.and(predicate,
                        cb.lessThanOrEqualTo(root.get("paymentFrom"), today),
                        cb.greaterThanOrEqualTo(root.get("paymentUntil"), today)
                );
            }

            return predicate;
        };

        Page<PaymentConcept> page = paymentConceptRepository.findAll(spec, pageable);
        List<PaymentConceptListResponseDto> content = page.map(this::toResponseDto).getContent();

        return SimplePageResponse.<PaymentConceptListResponseDto>builder()
                .content(content)
                .currentPage(page.getNumber())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private PaymentConceptListResponseDto toResponseDto(PaymentConcept concept) {
        boolean vigente = false;
        LocalDate today = LocalDate.now();
        if (concept.getPaymentFrom() != null && concept.getPaymentUntil() != null) {
            vigente = !today.isBefore(concept.getPaymentFrom()) && !today.isAfter(concept.getPaymentUntil());
        }

        BigDecimal min = null, max = null;
        String currency = null;
        if (concept.getAmounts() != null && !concept.getAmounts().isEmpty()) {
            List<BigDecimal> amounts = concept.getAmounts().stream()
                    .map(g -> g.getAmount())
                    .filter(a -> a != null)
                    .collect(Collectors.toList());

            if (!amounts.isEmpty()) {
                min = amounts.stream().min(BigDecimal::compareTo).orElse(null);
                max = amounts.stream().max(BigDecimal::compareTo).orElse(null);
                currency = concept.getAmounts().get(0).getCurrency();
            }
        }

        return PaymentConceptListResponseDto.builder()
                .id(concept.getId())
                .name(concept.getName())
                .academicYear(concept.getAcademicYear())
                .paymentFrom(concept.getPaymentFrom())
                .paymentUntil(concept.getPaymentUntil())
                .isActive(concept.isActive())
                .isVigente(vigente)
                .gradesCount(concept.getAmounts() != null ? concept.getAmounts().size() : 0)
                .amountsRange(PaymentConceptListResponseDto.AmountRangeDto.builder()
                        .min(min)
                        .max(max)
                        .currency(currency)
                        .build())
                .createdAt(concept.getCreatedAt())
                .build();
    }
}