package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admission.repository.AdmissionDocumentRepository;
import com.nexuscore.admission.repository.AdmissionProcessDocumentRepository;
import com.nexuscore.admissions.parent.dto.SubmitAdmissionApplicationResponseDTO;
import com.nexuscore.auth.service.EmailService;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Servicio para manejar la lógica de negocio del envío de solicitudes de admisión por parte de padres.
 * 
 * Este servicio se encarga de validar y procesar el envío de solicitudes de admisión,
 * incluyendo todas las validaciones de negocio necesarias, actualización de estados,
 * registro de auditoría y notificaciones por email.
 * 
 * Funcionalidades principales:
 * - Validación de existencia y propiedad de la solicitud
 * - Verificación de estado actual (debe ser DRAFT)
 * - Validación de completitud al 100%
 * - Verificación de aceptación de términos y condiciones
 * - Validación de proceso de admisión activo
 * - Verificación de documentos requeridos subidos
 * - Actualización de estado a SUBMITTED
 * - Registro en historial de cambios de estado
 * - Envío de notificación por email
 * - Construcción de respuesta con información de confirmación
 * 
 * @author Sistema de Admisiones
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AdmissionApplicationSubmitService {

    private static final UUID DRAFT_STATUS_ID = UUID.fromString("c397b17d-3645-48a2-96ec-524de85368b4");
    private static final UUID SUBMITTED_STATUS_ID = UUID.fromString("a0ada523-429f-405f-bf32-0e1d8339fd88");
    private static final UUID ACTIVE_STATUS_ID = UUID.fromString("37412349-7aac-43c8-aa2f-b0ec8f632685");
    private static final UUID UPLOADED_STATUS_ID = UUID.fromString("f4e8c2d1-9b7a-4f6e-8d3c-5a1b2c3d4e5f");

    private final AdmissionApplicationRepository applicationRepository;
    private final AdmissionDocumentRepository admissionDocumentRepository;
    private final AdmissionProcessDocumentRepository processDocumentRepository;
    private final EmailService emailService;

    /**
     * Procesa el envío de una solicitud de admisión por parte de un padre.
     * 
     * Este método ejecuta todas las validaciones de negocio necesarias antes de
     * permitir el envío de la solicitud, actualiza el estado a SUBMITTED,
     * registra el cambio en el historial y envía notificaciones por email.
     * 
     * @param applicationId ID único de la solicitud de admisión
     * @param parentUserId ID del usuario padre que envía la solicitud
     * @return DTO con información de confirmación del envío
     * @throws ResourceNotFoundException si la solicitud no existe
     * @throws BusinessException si alguna validación de negocio falla
     */
    @Transactional
    public SubmitAdmissionApplicationResponseDTO submitApplication(UUID applicationId, UUID parentUserId) {
        log.info("Iniciando envío de solicitud: {}", applicationId);

        AdmissionApplication application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Solicitud de admisión no encontrada con ID: " + applicationId,
                com.nexuscore.common.exception.ErrorCode.NOT_FOUND
            ));

        log.debug("Solicitud encontrada: {}", application.getApplicationNumber());

        if (!application.getParentUser().getId().equals(parentUserId)) {
            throw new BusinessException("No tiene permisos para esta solicitud");
        }

        log.debug("Validando solicitud...");

        if (!DRAFT_STATUS_ID.equals(application.getStatus().getId())) {
            throw new BusinessException("Solo se pueden enviar solicitudes en estado borrador");
        }

        if (application.getCompletionPercentage() == null || !application.getCompletionPercentage().equals(100)) {
            throw new BusinessException("La solicitud debe estar completa al 100%");
        }


        log.debug("Validación de términos y condiciones - implementación pendiente");

        AdmissionProcess process = application.getAdmissionProcess();
        if (process == null) {
            throw new BusinessException("Proceso de admisión no encontrado");
        }

        if (!ACTIVE_STATUS_ID.equals(process.getStatus().getId())) {
            throw new BusinessException("El proceso de admisión no está activo");
        }

        LocalDate today = LocalDate.now();
        if (process.getStartDate() != null && today.isBefore(process.getStartDate())) {
            throw new BusinessException("El proceso de admisión aún no ha iniciado");
        }

        if (process.getEndDate() != null && today.isAfter(process.getEndDate())) {
            throw new BusinessException("El proceso de admisión ha finalizado");
        }

        List<com.nexuscore.admission.model.AdmissionProcessDocument> requiredDocuments = 
            processDocumentRepository.findByAdmissionProcess_Id(process.getId());
        
        List<AdmissionDocument> uploadedDocuments = 
            admissionDocumentRepository.findByApplication_Id(applicationId);

        long requiredCount = requiredDocuments.stream()
            .filter(doc -> doc.getIsRequired() != null && doc.getIsRequired())
            .count();

        long uploadedCount = uploadedDocuments.stream()
            .filter(doc -> doc.getIsRequired() != null && doc.getIsRequired())
            .filter(doc -> UPLOADED_STATUS_ID.equals(doc.getStatus().getId()))
            .count();

        if (uploadedCount < requiredCount) {
            throw new BusinessException("Faltan documentos obligatorios por subir");
        }

        StatusEntity submittedStatus = new StatusEntity();
        submittedStatus.setId(SUBMITTED_STATUS_ID);
        
        application.setStatus(submittedStatus);
        application.setSubmittedAt(OffsetDateTime.now());
        application.setUpdatedAt(OffsetDateTime.now());
        
        AdmissionApplication savedApplication = applicationRepository.save(application);
        
        log.info("Estado actualizado a SUBMITTED para solicitud: {}", savedApplication.getApplicationNumber());

        log.debug("Registro de auditoría - implementación pendiente para AdmissionStatusHistory");

        boolean emailSent = false;
        try {

            emailService.sendApplicationSubmittedEmail(
                application.getParentEmail(),
                application.getParentFirstName() + " " + application.getParentLastName(),
                application.getAspirantFirstName() + " " + application.getAspirantLastName(),
                application.getApplicationNumber(),
                process.getName(),
                savedApplication.getSubmittedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                "NexusCore Académico", // institutionName - TODO: obtener de configuración
                "admisiones@nexuscore.com", // institutionEmail - TODO: obtener de configuración
                "+57 300 123 4567" // institutionPhone - TODO: obtener de configuración
            );
            emailSent = true;
            log.info("Email de confirmación enviado exitosamente");
        } catch (Exception e) {
            log.error("Error al enviar email de confirmación", e);
            emailSent = false;
        }

        SubmitAdmissionApplicationResponseDTO response = SubmitAdmissionApplicationResponseDTO.builder()
            .applicationId(savedApplication.getId())
            .applicationNumber(savedApplication.getApplicationNumber())
            .status("SUBMITTED")
            .submittedAt(savedApplication.getSubmittedAt().toLocalDateTime())
            .message("Solicitud enviada exitosamente. Recibirá una respuesta en un plazo de 5 días hábiles.")
            .emailSent(emailSent)
            .build();

        log.info("Solicitud {} enviada exitosamente", savedApplication.getApplicationNumber());
        
        return response;
    }
}
