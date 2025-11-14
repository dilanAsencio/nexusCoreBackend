package com.nexuscore.payment.service;


import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.model.PersonEntity;
import com.nexuscore.academic.repository.PersonRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import com.nexuscore.payment.dto.AdmissionChargeDtos;
import com.nexuscore.payment.model.*;
import com.nexuscore.payment.repository.AdmissionChargeRepository;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.common.model.PaymentPurposeDict;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AdmissionChargeParentService {

    private final AdmissionChargeRepository admissionChargeRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final PersonRepository personRepository;

    @Transactional(readOnly = true)
    public SimplePageResponse<AdmissionChargeDtos.ParentPaymentConceptDto> findPaymentConceptsForParent(
            UUID parentUserId,
            Integer academicYear,
            Boolean isActive,
            Boolean isVigente,
            Pageable pageable
    ) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("El contexto del tenant (tenantId) es nulo.");
        }

        Specification<AdmissionCharge> spec = (root, query, cb) -> {

            Join<AdmissionCharge, AdmissionApplication> appJoin = root.join("admissionApplication");
            Join<AdmissionCharge, PaymentConceptAmount> pcaJoin = root.join("paymentConceptAmount");
            Join<PaymentConceptAmount, PaymentConcept> pcJoin = pcaJoin.join("paymentConcept");

            Predicate predicate = cb.equal(pcJoin.get("tenant"), tenantId);

            UserEntity parent = userRepository.findByIdAndTenantId(parentUserId, tenantId).orElse(null);
            predicate = cb.and(predicate, cb.equal(appJoin.get("parentUser").get("id"), parentUserId));


            if (academicYear != null) {
                predicate = cb.and(predicate, cb.equal(pcJoin.get("academicYear"), academicYear));
            }


            if (isActive != null) {
                predicate = cb.and(predicate, cb.equal(pcJoin.get("isActive"), isActive));
            }


            if (Boolean.TRUE.equals(isVigente)) {
                LocalDate today = LocalDate.now();
                predicate = cb.and(predicate,
                        cb.lessThanOrEqualTo(pcJoin.get("paymentFrom"), today),
                        cb.greaterThanOrEqualTo(pcJoin.get("paymentUntil"), today)
                );
            }


            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("status", JoinType.INNER);

                Fetch<AdmissionCharge, PaymentConceptAmount> pcaFetch = root.fetch("paymentConceptAmount", JoinType.INNER);
                pcaFetch.fetch("grade", JoinType.LEFT);
                pcaFetch.fetch("campus", JoinType.LEFT);
                pcaFetch.fetch("campusBranch", JoinType.LEFT);

                Fetch<PaymentConceptAmount, PaymentConcept> pcFetch = pcaFetch.fetch("paymentConcept", JoinType.INNER);
                pcFetch.fetch("paymentPurpose", JoinType.LEFT);
            }

            return predicate;
        };


        Pageable remappedPageable = remapSortProperty(pageable, "createdAt", "createdAt");
        remappedPageable = remapSortProperty(remappedPageable, "studentName", "admissionApplication.student.fullName");
        remappedPageable = remapSortProperty(remappedPageable, "gradeName", "paymentConceptAmount.grade.name");
        remappedPageable = remapSortProperty(remappedPageable, "paymentFrom", "paymentConceptAmount.paymentConcept.paymentFrom");
        remappedPageable = remapSortProperty(remappedPageable, "paymentUntil", "paymentConceptAmount.paymentConcept.paymentUntil");
        remappedPageable = remapSortProperty(remappedPageable, "statusName", "status.name");
        remappedPageable = remapSortProperty(remappedPageable, "amount", "paymentConceptAmount.amount");
        remappedPageable = remapSortProperty(remappedPageable, "paymentPurposeName", "paymentConceptAmount.paymentConcept.paymentPurpose.name");

        Page<AdmissionCharge> page = admissionChargeRepository.findAll(spec, remappedPageable);

        List<AdmissionChargeDtos.ParentPaymentConceptDto> content = page.map(this::toParentPaymentConceptDto).getContent();

        return SimplePageResponse.<AdmissionChargeDtos.ParentPaymentConceptDto>builder()
                .content(content)
                .currentPage(page.getNumber())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    public String paymentButton(UUID chargeId) throws InterruptedException {
        AdmissionCharge admissionCharge = admissionChargeRepository.findById(chargeId)
                .orElseThrow(() -> new EntityNotFoundException("Proceso de pago no encontrado."));

        StatusEntity status = statusRepository.findByCode(StatusConstants.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Status not found", ErrorCode.NOT_FOUND));

        UUID userId = SecurityUtils.getCurrentUserId();
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
        admissionChargeRepository.approveCharge(
                chargeId,
                status,
                user,
                OffsetDateTime.now()
        );

        PersonEntity student = personRepository.findById(admissionCharge.getStudent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
        student.setIsActive(true);
        student.setStatus(status);
        personRepository.save(student);

        log.info("sleeping 5s");
        Thread.sleep(5000);

        return "Aprobado con exito";

    }

    /**
     * Helper para mapear un AdmissionCharge al DTO de respuesta del padre.
     */
    private AdmissionChargeDtos.ParentPaymentConceptDto toParentPaymentConceptDto(AdmissionCharge charge) {
        if (charge == null) return null;

        PaymentConceptAmount amount = charge.getPaymentConceptAmount();
        PaymentConcept concept = (amount != null) ? amount.getPaymentConcept() : null;
        AdmissionApplication application = charge.getAdmissionApplication();
        PersonEntity student = (charge.getStudent() != null) ? charge.getStudent() : null;

        Campus campus = (amount != null) ? amount.getCampus() : null;
        CampusBranch branch = (amount != null) ? amount.getCampusBranch() : null;
        AcademicGrade grade = (amount != null) ? amount.getGrade() : null;
        PaymentPurposeDict purpose = (concept != null) ? concept.getPaymentPurpose() : null;

        return AdmissionChargeDtos.ParentPaymentConceptDto.builder()
                .id(charge.getId())
                .studentName(student != null ? student.getFullName() : null)

                .campusId(campus != null ? campus.getId() : null)
                .campusName(campus != null ? campus.getName() : null)
                .campusBranchId(branch != null ? branch.getId() : null)
                .campusBranchName(branch != null ? branch.getName() : null)
                .gradeId(grade != null ? grade.getId() : null)
                .gradeName(grade != null ? grade.getName() : null)

                .paymentFrom(concept != null ? concept.getPaymentFrom() : null)
                .paymentUntil(concept != null ? concept.getPaymentUntil() : null)

                .statusId(charge.getStatus() != null ? charge.getStatus().getId() : null)
                .statusName(charge.getStatus() != null ? charge.getStatus().getName() : null)

                .paymentPurposeId(purpose != null ? purpose.getId() : null)
                .paymentPurposeName(purpose != null ? purpose.getName() : null)
                .amount(amount != null ? amount.getAmount() : null)

                .paymentConceptId(concept != null ? concept.getId() : null)
                .paymentConceptName(concept != null ? concept.getName() : null)

                .createdAt(charge.getCreatedAt())
                .build();
    }

    /**
     * Helper para remapear las propiedades de ordenamiento (Sort).
     */
    private Pageable remapSortProperty(Pageable pageable, String from, String to) {
        Sort oldSort = pageable.getSort();
        if (oldSort.isUnsorted()) {
            return pageable;
        }

        List<Sort.Order> newOrders = oldSort.stream()
                .map(order -> {
                    if (order.getProperty().equalsIgnoreCase(from)) {
                        return new Sort.Order(order.getDirection(), to);
                    }
                    return order;
                })
                .collect(Collectors.toList());

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(newOrders));
    }
}