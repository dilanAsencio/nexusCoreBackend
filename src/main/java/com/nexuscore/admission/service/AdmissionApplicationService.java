package com.nexuscore.admission.service;

import com.nexuscore.academic.model.PersonEntity;
import com.nexuscore.academic.repository.PersonRepository;
import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionComment;
import com.nexuscore.admission.repository.*;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.service.EmailService;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import com.nexuscore.payment.model.AdmissionCharge;
import com.nexuscore.payment.model.PaymentConceptAmount;
import com.nexuscore.payment.repository.AdmissionChargeRepository;
import com.nexuscore.payment.repository.PaymentConceptAmountRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdmissionApplicationService {

    private final AdmissionApplicationRepository admissionApplicationRepository;
    private final AdmissionCommentRepository commentRepository;
    private final StatusRepository statusRepository;
    private final UserRepository  userRepository;
    private final EmailService emailService;
    private final PersonRepository personRepository;
    private final AdmissionChargeRepository admissionChargeRepository;
    private final PaymentConceptAmountRepository paymentConceptAmountRepository;

    @Transactional
    public Map<String, Object> listAdmissionApplications(
            UUID processId,
            String status,
            UUID campusBranchId,
            UUID gradeId,
            String createdAtFrom,
            String createdAtTo,
            String search,
            Pageable pageable
    ) {
        UUID tenantId = TenantContext.getTenantId();
        Page<AdmissionApplicationResponseDTO> page = admissionApplicationRepository.findAllFiltered(
                tenantId, processId, status, campusBranchId, gradeId, createdAtFrom, createdAtTo, search, pageable
        );

        Map<String, Object> response = new HashMap<>();
        response.put("content", page.getContent());
        response.put("totalElements", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("currentPage", page.getNumber());

        return response;
    }

    /**
     * Obtiene el detalle completo de una solicitud de admisión
     * incluyendo aspirante, acudiente, documentos, historial y comentarios.
     *
     * @param applicationId ID de la solicitud
     * @return Detalle completo de la solicitud
     */
    @Transactional(readOnly = true)
    public AdmissionApplicationDetailResponseDTO getDetailedApplication(UUID applicationId) {
        UUID tenantId = TenantContext.getTenantId();
        try {
            Optional<AdmissionApplicationDetailResponseDTO> result =
                    admissionApplicationRepository.findDetailedById(tenantId, applicationId);

            return result.orElseThrow(() -> new ResourceNotFoundException(
                    "No se encontró la solicitud con el ID especificado.", ErrorCode.NOT_FOUND)
            );

        } catch (ResourceNotFoundException e) {
            log.warn("Solicitud {} no encontrada", applicationId);
            throw e;

        } catch (Exception ex) {
            log.error("Error al obtener detalle de solicitud {}: {}", applicationId, ex.getMessage(), ex);
            throw new RuntimeException("Error interno al consultar el detalle de la solicitud");
        }
    }

    @Transactional
    public ApproveAdmissionApplicationResponseDTO approveApplication(UUID applicationId,
                                                                     ApproveAdmissionApplicationRequestDTO request) {

        UUID userId = SecurityUtils.getCurrentUserId();

        AdmissionApplication app = admissionApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("La solicitud de admisión no existe"));

        if (
                !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.PENDING)
                    && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.IN_PROGRESS)
                    && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.UNDER_REVIEW)
                    && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.DRAFT)
                    && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.SUBMITTED)
        ) {
            throw new IllegalStateException("La solicitud no puede ser aprobada en su estado actual: " + app.getStatus());
        }

        PaymentConceptAmount paymentConceptAmount = paymentConceptAmountRepository.findByGradeIdAndCampusIdAndCampusBranchId(app.getAcademicGrade().getId(), app.getCampusBranch().getCampusId(), app.getCampusBranch().getId())
                .orElseThrow(() -> new IllegalStateException("La solicitud no puede ser aprobada debido a que no existe un concepto de pago activo para este grado."));

        StatusEntity status = statusRepository.findByCode(StatusConstants.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Status not found", ErrorCode.NOT_FOUND));

        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
        app.setStatus(status);
        app.setUpdatedAt(OffsetDateTime.now());
        app.setUpdatedBy(user);
        admissionApplicationRepository.save(app);

        AdmissionComment comment = new AdmissionComment();
        comment.setApplication(app);
        comment.setUser(user);
        comment.setComment(request.getComments() != null ? request.getComments() : "Solicitud aprobada");
        comment.setIsInternal(false);
        comment.setCreatedAt(OffsetDateTime.now());
        commentRepository.save(comment);

        boolean emailSent = false;
        if (request.getSendEmail()) {
            try {
                emailService.sendApprovedApplicationEmail(
                        app.getParentFirstName(),
                        app.getParentEmail(),
                        app.getApplicationNumber(),
                        request.getNextSteps()
                );
                emailSent = true;
            } catch (Exception e) {
                emailSent = false;
            }
        }

        StatusEntity statusPending = statusRepository.findByCode(StatusConstants.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Status not found", ErrorCode.NOT_FOUND));

        PersonEntity student = new PersonEntity();
        student.setTenantId(app.getTenantId());
        student.setPersonTypeId(UUID.fromString("889c17e9-bd37-4522-a790-7dc5c0a148c6"));
        student.setFirstName(app.getAspirantFirstName());
        student.setLastName(app.getAspirantLastName());
        student.setDocumentType(String.valueOf(app.getAspirantDocumentType().getId()));
        student.setDocumentNumber(app.getAspirantDocumentNumber());
        student.setIsActive(false);
        student.setStatus(statusPending);
        student.setDateOfBirth(app.getAspirantDateOfBirth());
        personRepository.save(student);

        AdmissionCharge charge = new AdmissionCharge();
        charge.setTenantId(app.getTenantId());
        charge.setAdmissionApplication(app);
        charge.setPaymentConceptAmount(paymentConceptAmount);
        charge.setStudent(student);
        charge.setStatus(statusPending);
        charge.setCreatedAt(OffsetDateTime.now());
        charge.setCreatedBy(user);
        admissionChargeRepository.save(charge);

        ApproveAdmissionApplicationResponseDTO response = new ApproveAdmissionApplicationResponseDTO();
        response.setApplicationId(app.getId());
        response.setApplicationNumber(app.getApplicationNumber());
        response.setStatus(app.getStatus().getName());
        response.setApprovedBy(user.getId());
        response.setApprovedAt(OffsetDateTime.now());
        response.setEmailSent(emailSent);
        response.setMessage(emailSent
                ? "Solicitud aprobada exitosamente. Se ha enviado notificación al padre."
                : "Solicitud aprobada, pero no se pudo enviar el correo de notificación.");

        return response;
    }

    @Transactional
    public RejectAdmissionApplicationResponseDTO rejectApplication(UUID applicationId,
                                                                   RejectAdmissionApplicationRequestDTO request) {

        UUID userId = SecurityUtils.getCurrentUserId();

        AdmissionApplication app = admissionApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("La solicitud de admisión no existe"));


        if (
                !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.PENDING)
                        && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.IN_PROGRESS)
                        && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.UNDER_REVIEW)
                        && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.DRAFT)
                        && !app.getStatus().getCode().equalsIgnoreCase(StatusConstants.SUBMITTED)
        ) {
            throw new IllegalStateException("La solicitud no puede ser rechazada en su estado actual: " + app.getStatus().getName());
        }

        if (request.getReason() == null || request.getReason().isBlank()) {
            throw new IllegalArgumentException("El motivo de rechazo es obligatorio");
        }

        StatusEntity status = statusRepository.findByCode(StatusConstants.REJECTED)
                .orElseThrow(() -> new ResourceNotFoundException("Status REJECTED no encontrado", ErrorCode.NOT_FOUND));

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));

        app.setStatus(status);
        app.setUpdatedAt(OffsetDateTime.now());
        app.setUpdatedBy(user);
        app.setRejectionReason(request.getReason());
        app.setRejectionComments(request.getComments());
        admissionApplicationRepository.save(app);

        // Registrar comentario
        AdmissionComment comment = new AdmissionComment();
        comment.setApplication(app);
        comment.setUser(user);
        comment.setComment(request.getComments() != null ? request.getComments() : "Solicitud rechazada");
        comment.setIsInternal(false);
        comment.setCreatedAt(OffsetDateTime.now());
        commentRepository.save(comment);

        // Enviar email
        boolean emailSent = false;
        if (request.getSendEmail() != null && request.getSendEmail()) {
            try {
                emailService.sendRejectedApplicationEmail(
                        app.getParentFirstName(),
                        app.getParentEmail(),
                        app.getApplicationNumber(),
                        request.getReason(),
                        request.getComments()
                );
                emailSent = true;
            } catch (Exception e) {
                emailSent = false;
            }
        }

        // Construir DTO de respuesta
        RejectAdmissionApplicationResponseDTO response = new RejectAdmissionApplicationResponseDTO();
        response.setApplicationId(app.getId());
        response.setApplicationNumber(app.getApplicationNumber());
        response.setStatus(app.getStatus().getName());
        response.setRejectedBy(user.getId());
        response.setRejectedAt(OffsetDateTime.now());
        response.setEmailSent(emailSent);
        response.setMessage(emailSent
                ? "Solicitud rechazada exitosamente. Se ha enviado notificación al padre."
                : "Solicitud rechazada, pero no se pudo enviar el correo de notificación.");

        return response;
    }

    @Transactional
    public InternalCommentResponseDTO addInternalComment(UUID applicationId, AddInternalCommentRequestDTO request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        UserEntity user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));

        AdmissionApplication app = admissionApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("La solicitud de admisión no existe"));

        OffsetDateTime now = OffsetDateTime.now();

        AdmissionComment comment = new AdmissionComment();
        comment.setApplication(app);
        comment.setUser(user);
        comment.setComment(request.getComment());
        comment.setIsInternal(true);
        comment.setCreatedAt(now);

        commentRepository.save(comment);

        InternalCommentResponseDTO response = InternalCommentResponseDTO.builder()
                .commentId(comment.getId())
                .applicationId(app.getId())
                .userId(user.getId())
                .userName(user.getFullName())
                .comment(comment.getComment())
                .createdAt(now)
                .canEdit(true)
                .editUntil(now.plusMinutes(30))
                .build();

        return response;
    }

}
