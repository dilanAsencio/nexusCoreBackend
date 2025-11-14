package com.nexuscore.payment.service;

import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.model.PersonEntity;
import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.payment.dto.StudentPaymentDtos;
import com.nexuscore.payment.model.AdmissionCharge;
import com.nexuscore.payment.model.PaymentConceptAmount;
import com.nexuscore.payment.repository.AdmissionChargeRepository;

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
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StudentPaymentService {

    private final AdmissionChargeRepository admissionChargeRepository;

    @Transactional(readOnly = true)
    public SimplePageResponse<StudentPaymentDtos.StudentPaymentResponseDto> findStudentsForAdmin(
            UUID gradeId,
            UUID campusId,
            Pageable pageable
    ) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("El contexto del tenant (tenantId) es nulo.");
        }

        Specification<AdmissionCharge> spec = (root, query, cb) -> {

            Join<AdmissionCharge, PaymentConceptAmount> pcaJoin = root.join("paymentConceptAmount");
            Join<PaymentConceptAmount, AcademicGrade> gradeJoin = pcaJoin.join("grade", JoinType.LEFT);
            Join<PaymentConceptAmount, Campus> campusJoin = pcaJoin.join("campus", JoinType.LEFT);

            Predicate predicate = cb.equal(root.get("tenantId"), tenantId);

            if (gradeId != null) {
                predicate = cb.and(predicate, cb.equal(gradeJoin.get("id"), gradeId));
            }

            if (campusId != null) {
                predicate = cb.and(predicate, cb.equal(campusJoin.get("id"), campusId));
            }

            Join<AdmissionCharge, StatusEntity> statusJoin = root.join("status");
            predicate = cb.and(predicate, cb.equal(statusJoin.get("code"), "APPROVED"));

            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("student", JoinType.LEFT);
                Fetch<AdmissionCharge, PaymentConceptAmount> pcaFetch = root.fetch("paymentConceptAmount", JoinType.INNER);
                pcaFetch.fetch("grade", JoinType.LEFT);
                pcaFetch.fetch("campus", JoinType.LEFT);
                pcaFetch.fetch("campusBranch", JoinType.LEFT);
            }

            return predicate;
        };

        Pageable remappedPageable = remapSortProperty(pageable, "createdAt", "createdAt");
        remappedPageable = remapSortProperty(remappedPageable, "studentFirstName", "student.firstName");
        remappedPageable = remapSortProperty(remappedPageable, "studentLastName", "student.lastName");
        remappedPageable = remapSortProperty(remappedPageable, "gradeName", "paymentConceptAmount.grade.name");
        remappedPageable = remapSortProperty(remappedPageable, "campusName", "paymentConceptAmount.campus.name");

        Page<AdmissionCharge> page = admissionChargeRepository.findAll(spec, remappedPageable);

        List<StudentPaymentDtos.StudentPaymentResponseDto> content = page.map(this::toStudentPaymentDto).getContent();

        return SimplePageResponse.<StudentPaymentDtos.StudentPaymentResponseDto>builder()
                .content(content)
                .currentPage(page.getNumber())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public StudentPaymentDtos.StudentDetailResponseDto findStudentDetailsById(UUID studentId) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("El contexto del tenant (tenantId) es nulo.");
        }

        AdmissionCharge charge = admissionChargeRepository.findLatestChargeForStudent(studentId, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró información de admisión para el estudiante con ID: " + studentId));

        return toStudentDetailDto(charge);
    }

    @Transactional(readOnly = true)
    public SimplePageResponse<StudentPaymentDtos.StudentPaymentResponseDto> findStudentsForParent(
            UUID parentUserId,
            Pageable pageable
    ) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("El contexto del tenant (tenantId) es nulo.");
        }

        Specification<AdmissionCharge> spec = (root, query, cb) -> {

            Join<AdmissionCharge, AdmissionApplication> appJoin = root.join("admissionApplication");
            Join<AdmissionApplication, UserEntity> parentJoin = appJoin.join("parentUser");

            Predicate predicate = cb.equal(root.get("tenantId"), tenantId);

            predicate = cb.and(predicate, cb.equal(parentJoin.get("id"), parentUserId));

            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("student", JoinType.LEFT);
                Fetch<AdmissionCharge, PaymentConceptAmount> pcaFetch = root.fetch("paymentConceptAmount", JoinType.INNER);
                pcaFetch.fetch("grade", JoinType.LEFT);
                pcaFetch.fetch("campus", JoinType.LEFT);
                pcaFetch.fetch("campusBranch", JoinType.LEFT);
            }

            return predicate;
        };

        Pageable remappedPageable = remapSortProperty(pageable, "createdAt", "createdAt");
        remappedPageable = remapSortProperty(remappedPageable, "studentFirstName", "student.firstName");
        remappedPageable = remapSortProperty(remappedPageable, "studentLastName", "student.lastName");
        remappedPageable = remapSortProperty(remappedPageable, "gradeName", "paymentConceptAmount.grade.name");

        Page<AdmissionCharge> page = admissionChargeRepository.findAll(spec, remappedPageable);

        List<StudentPaymentDtos.StudentPaymentResponseDto> content = page.map(this::toStudentPaymentDto).getContent();

        return SimplePageResponse.<StudentPaymentDtos.StudentPaymentResponseDto>builder()
                .content(content)
                .currentPage(page.getNumber())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    /**
     * Helper para mapear AdmissionCharge a DTO de Estudiante.
     */
    private StudentPaymentDtos.StudentPaymentResponseDto toStudentPaymentDto(AdmissionCharge charge) {
        if (charge == null) return null;

        PersonEntity student = charge.getStudent();
        PaymentConceptAmount amount = charge.getPaymentConceptAmount();

        Campus campus = (amount != null) ? amount.getCampus() : null;
        CampusBranch branch = (amount != null) ? amount.getCampusBranch() : null;
        AcademicGrade grade = (amount != null) ? amount.getGrade() : null;

        return StudentPaymentDtos.StudentPaymentResponseDto.builder()
                .id(charge.getStudent().getId())
                .studentFirstName(student != null ? student.getFirstName() : null)
                .studentLastName(student != null ? student.getLastName() : null)

                .campusId(campus != null ? campus.getId() : null)
                .campusName(campus != null ? campus.getName() : null)
                .campusBranchId(branch != null ? branch.getId() : null)
                .campusBranchName(branch != null ? branch.getName() : null)
                .gradeId(grade != null ? grade.getId() : null)
                .gradeName(grade != null ? grade.getName() : null)

                .createdAt(charge.getCreatedAt())
                .build();
    }

    private StudentPaymentDtos.StudentDetailResponseDto toStudentDetailDto(AdmissionCharge charge) {
        if (charge == null) return null;

        PersonEntity student = charge.getStudent();
        AdmissionApplication application = charge.getAdmissionApplication();
        PaymentConceptAmount amount = charge.getPaymentConceptAmount();

        UUID studentId = null;
        String studentName = null;
        LocalDate dateOfBirth = null;
        Integer age = null;
        String address = null;
        if (student != null) {
            studentId = student.getId();
            studentName = student.getFullName();
            dateOfBirth = student.getDateOfBirth();
            address = application.getParentAddress().get("street").toString() + ", " + application.getParentAddress().get("city").toString();
            if (dateOfBirth != null) {
                age = Period.between(dateOfBirth, LocalDate.now()).getYears();
            }
        }

        UserEntity parent = (application != null) ? application.getParentUser() : null;
        String parentName = (parent != null) ? parent.getFullName() : null;

        CampusBranch branch = (amount != null) ? amount.getCampusBranch() : null;
        AcademicGrade grade = (amount != null) ? amount.getGrade() : null;

        return StudentPaymentDtos.StudentDetailResponseDto.builder()
                .id(studentId)
                .studentName(studentName)
                .dateOfBrith(dateOfBirth)
                .age(age)
                .campusId(branch != null ? branch.getCampus().getId() : null)
                .campusName(branch != null ? branch.getCampus().getName() : null)
                .campusBranchId(branch != null ? branch.getId() : null)
                .campusBranchName(branch != null ? branch.getName() : null)
                .gradeId(grade != null ? grade.getId() : null)
                .gradeName(grade != null ? grade.getName() : null)
                .address(address)
                .parentName(parentName)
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