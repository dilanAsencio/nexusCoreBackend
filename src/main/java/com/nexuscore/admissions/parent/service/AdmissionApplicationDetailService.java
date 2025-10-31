package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.admission.model.AdmissionStatusHistory;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admission.repository.AdmissionDocumentRepository;
import com.nexuscore.admission.repository.AdmissionStatusHistoryRepository;
import com.nexuscore.admissions.parent.dto.AdmissionApplicationDetailParentResponseDTO;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.constants.StatusConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for retrieving detailed admission application information for parents
 * 
 * Handles the business logic for getting comprehensive application details including:
 * - Complete form information
 * - Document status and information
 * - Status history timeline (without internal comments)
 * - Security validation (only application owner can view)
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-15
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdmissionApplicationDetailService {

    private final AdmissionApplicationRepository applicationRepository;
    private final AdmissionDocumentRepository documentRepository;
    private final AdmissionStatusHistoryRepository statusHistoryRepository;
    private final StatusRepository statusRepository;

    /**
     * Retrieves detailed information of an admission application for a parent.
     * 
     * This method performs the following operations:
     * 1. Validates that the application exists and belongs to the tenant
     * 2. Validates that the parent is the owner of the application
     * 3. Retrieves all related information (documents, status history)
     * 4. Builds a comprehensive response DTO with all details
     * 5. Generates status timeline without internal comments
     * 6. Determines edit/delete permissions based on current status
     * 
     * @param applicationId the ID of the application to retrieve
     * @param parentId      the ID of the authenticated parent
     * @return AdmissionApplicationDetailParentResponseDTO with complete application details
     * @throws IllegalArgumentException if any ID is null
     * @throws RuntimeException         if application not found or access denied
     */
    @Transactional(readOnly = true)
    public AdmissionApplicationDetailParentResponseDTO getApplicationDetail(
            UUID applicationId,
            UUID parentId) {

        validateInputParameters(applicationId, parentId);

        AdmissionApplication application = validateAndGetApplication(applicationId, parentId);

        StatusEntity statusUploaded = statusRepository.findByCode(StatusConstants.UPLOADED)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el estado con el ID especificado.", ErrorCode.NOT_FOUND)
        );

        List<AdmissionDocument> documents = documentRepository.findByApplication_IdAndStatus(applicationId, statusUploaded);
        List<AdmissionStatusHistory> statusHistory = statusHistoryRepository
                .findByApplication_IdOrderByChangedAtAsc(applicationId);

        log.info("Retrieved application detail: applicationId={}, parentId={}, status={}, documents={}, historyEntries={}",
                applicationId, parentId, application.getStatus().getCode(), documents.size(), statusHistory.size());

        return buildDetailResponse(application, documents, statusHistory);
    }

    /**
     * Validates that all input parameters are not null.
     */
    private void validateInputParameters(UUID applicationId, UUID parentId) {
        if (applicationId == null) {
            log.error("Application ID cannot be null");
            throw new IllegalArgumentException("Application ID is required");
        }

        if (parentId == null) {
            log.error("Parent ID cannot be null");
            throw new IllegalArgumentException("Parent ID is required");
        }
    }

    /**
     * Validates and retrieves the admission application.
     * Ensures the application exists and the parent is the owner.
     */
    private AdmissionApplication validateAndGetApplication(UUID applicationId, UUID parentId) {
        AdmissionApplication application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> {
                    log.error("Admission application not found: applicationId={}", applicationId);
                    return new RuntimeException("Admission application not found");
                });

        if (!parentId.equals(application.getParentUser().getId())) {
            log.warn("Access denied: parentId={} is not the owner of applicationId={}", parentId, applicationId);
            throw new RuntimeException("No tiene permisos para ver esta solicitud");
        }

        log.debug("Application validated: applicationId={}, parentId={}, status={}",
                applicationId, parentId, application.getStatus().getCode());

        return application;
    }

    /**
     * Builds the comprehensive detail response DTO.
     */
    private AdmissionApplicationDetailParentResponseDTO buildDetailResponse(
            AdmissionApplication application,
            List<AdmissionDocument> documents,
            List<AdmissionStatusHistory> statusHistory) {

        return AdmissionApplicationDetailParentResponseDTO.builder()
                .admissionProcessId(application.getAdmissionProcess().getId())
                .applicationId(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .status(application.getStatus().getCode())
                .statusLabel(getStatusLabel(application.getStatus().getCode()))
                .statusDescription(getStatusDescription(application.getStatus().getCode()))
                .process(buildProcessInfo(application))
                .campus(buildCampusInfo(application))
                .grade(buildGradeInfo(application))
                .aspirant(buildAspirantInfo(application))
                .parent(buildParentInfo(application))
                .emergencyContact(buildEmergencyContactInfo(application))
                .documents(buildDocumentsInfo(documents))
                .timeline(buildTimeline(statusHistory))
                .canEdit(canEditApplication(application.getStatus().getCode()))
                .canDelete(canDeleteApplication(application.getStatus().getCode()))
                .completionPercentage(application.getCompletionPercentage())
                .createdAt(application.getCreatedAt())
                .submittedAt(application.getSubmittedAt())
                .build();
    }

    /**
     * Builds process information DTO.
     */
    private AdmissionApplicationDetailParentResponseDTO.ProcessInfoDTO buildProcessInfo(AdmissionApplication application) {
        return AdmissionApplicationDetailParentResponseDTO.ProcessInfoDTO.builder()
                .processId(application.getAdmissionProcess().getId())
                .name(application.getAdmissionProcess().getName())
                .academicYear(application.getAdmissionProcess().getAcademicYear())
                .build();
    }

    /**
     * Builds campus information DTO.
     * Handles null values gracefully for optional fields.
     */
    private AdmissionApplicationDetailParentResponseDTO.CampusInfoDTO buildCampusInfo(AdmissionApplication application) {
        return AdmissionApplicationDetailParentResponseDTO.CampusInfoDTO.builder()
                .campusId(application.getCampusBranch().getId())
                .name(application.getCampusBranch().getName())
                .address(application.getCampusBranch().getFullAddress() != null ? 
                    application.getCampusBranch().getFullAddress() : "")
                .city(application.getCampusBranch().getCity() != null ? 
                    application.getCampusBranch().getCity() : "")
                .build();
    }

    /**
     * Builds grade information DTO.
     * Handles null values gracefully for optional fields.
     */
    private AdmissionApplicationDetailParentResponseDTO.GradeInfoDTO buildGradeInfo(AdmissionApplication application) {
        return AdmissionApplicationDetailParentResponseDTO.GradeInfoDTO.builder()
                .gradeId(application.getAcademicGrade().getId())
                .name(application.getAcademicGrade().getName())
                .level("") // Academic level field not yet available in AcademicGrade model
                .order(application.getAcademicGrade().getGradeOrder() != null ? 
                    application.getAcademicGrade().getGradeOrder() : 0)
                .build();
    }

    /**
     * Builds aspirant information DTO.
     */
    private AdmissionApplicationDetailParentResponseDTO.AspirantInfoDTO buildAspirantInfo(AdmissionApplication application) {
        Integer age = null;
        if (application.getAspirantDateOfBirth() != null) {
            age = Period.between(application.getAspirantDateOfBirth(), LocalDate.now()).getYears();
        }

        return AdmissionApplicationDetailParentResponseDTO.AspirantInfoDTO.builder()
                .firstName(application.getAspirantFirstName())
                .lastName(application.getAspirantLastName())
                .documentTypeId(application.getAspirantDocumentType() != null ? application.getAspirantDocumentType().getId() : null)
                .documentNumber(application.getAspirantDocumentNumber())
                .dateOfBirth(application.getAspirantDateOfBirth() != null ? 
                    application.getAspirantDateOfBirth().format(DateTimeFormatter.ISO_LOCAL_DATE) : null)
                .age(age)
                .build();
    }

    /**
     * Builds parent information DTO.
     */
    private AdmissionApplicationDetailParentResponseDTO.ParentInfoDTO buildParentInfo(AdmissionApplication application) {
        return AdmissionApplicationDetailParentResponseDTO.ParentInfoDTO.builder()
                .firstName(application.getParentFirstName())
                .lastName(application.getParentLastName())
                .email(application.getParentEmail())
                .documentTypeId(application.getParentDocumentType() != null ? application.getParentDocumentType().getId() : null)
                .documentNumber(application.getParentDocumentNumber())
                .phone(application.getParentPhone())
                .relationship(application.getParentRelationship())
                .address(application.getParentAddress())
                .build();
    }

    /**
     * Builds emergency contact information DTO.
     * Safely splits the full name into first and last name.
     */
    private AdmissionApplicationDetailParentResponseDTO.EmergencyContactInfoDTO buildEmergencyContactInfo(AdmissionApplication application) {
        String firstName = "";
        String lastName = "";
        
        if (application.getEmergencyContactName() != null && !application.getEmergencyContactName().trim().isEmpty()) {
            String fullName = application.getEmergencyContactName().trim();
            String[] nameParts = fullName.split("\\s+", 2);
            
            firstName = nameParts[0];
            lastName = nameParts.length > 1 ? nameParts[1] : "";
        }
        
        return AdmissionApplicationDetailParentResponseDTO.EmergencyContactInfoDTO.builder()
                .firstName(firstName)
                .lastName(lastName)
                .phone(application.getEmergencyContactPhone() != null ? 
                    application.getEmergencyContactPhone() : "")
                .relationship(application.getEmergencyContactRelationship() != null ? 
                    application.getEmergencyContactRelationship() : "")
                .build();
    }

    /**
     * Builds documents information DTO list.
     */
    private List<AdmissionApplicationDetailParentResponseDTO.DocumentInfoDTO> buildDocumentsInfo(List<AdmissionDocument> documents) {
        return documents.stream()
                .map(doc -> AdmissionApplicationDetailParentResponseDTO.DocumentInfoDTO.builder()
                        .documentTypeId(doc.getDocumentType().getId())
                        .documentId(doc.getId())
                        .name(doc.getName())
                        .fileName(doc.getFileName())
                        .fileUrl(doc.getFileUrl())
                        .status(doc.getStatus().getCode())
                        .isRequired(doc.getIsRequired())
                        .uploadedAt(doc.getUploadedAt())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Builds timeline information DTO list from status history.
     * Filters out internal comments and provides user-friendly descriptions.
     * Returns empty list if no history is available.
     */
    private List<AdmissionApplicationDetailParentResponseDTO.TimelineItemDTO> buildTimeline(List<AdmissionStatusHistory> statusHistory) {
        if (statusHistory == null || statusHistory.isEmpty()) {
            log.debug("No status history available for timeline");
            return List.of();
        }
        
        return statusHistory.stream()
                .map(history -> {
                    try {
                        return AdmissionApplicationDetailParentResponseDTO.TimelineItemDTO.builder()
                                .status(history.getStatus().getCode())
                                .label(getStatusLabel(history.getStatus().getCode()))
                                .date(history.getChangedAt())
                                .description(getTimelineDescription(history.getStatus().getCode()))
                                .build();
                    } catch (Exception e) {
                        log.warn("Error building timeline item for status {}: {}", 
                                history.getStatus().getCode(), e.getMessage());
                        return null;
                    }
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());
    }

    /**
     * Gets user-friendly status label.
     * Returns empty string if statusCode is null.
     */
    private String getStatusLabel(String statusCode) {
        if (statusCode == null || statusCode.isEmpty()) {
            return "";
        }
        
        return switch (statusCode) {
            case "DRAFT" -> "Borrador";
            case "SUBMITTED" -> "Enviada";
            case "UNDER_REVIEW" -> "En revisión";
            case "PENDING_REVIEW" -> "Pendiente de revisión";
            case "PENDING_DOCUMENTS" -> "Documentos pendientes";
            case "IN_PROGRESS" -> "En proceso";
            case "APPROVED" -> "Aprobada";
            case "REJECTED" -> "Rechazada";
            case "CANCELLED" -> "Cancelada";
            case "WAITLISTED" -> "Lista de espera";
            default -> statusCode;
        };
    }

    /**
     * Gets user-friendly status description.
     */
    private String getStatusDescription(String statusCode) {
        if (statusCode == null || statusCode.isEmpty()) {
            return "Estado de la solicitud no disponible.";
        }
        
        return switch (statusCode) {
            case "DRAFT" -> "Su solicitud está en borrador. Puede continuar completando el formulario.";
            case "SUBMITTED" -> "Su solicitud fue enviada exitosamente y está siendo revisada por nuestro equipo de admisiones.";
            case "UNDER_REVIEW" -> "Su solicitud está siendo revisada por nuestro equipo de admisiones.";
            case "PENDING_REVIEW" -> "Su solicitud está siendo revisada por nuestro equipo de admisiones.";
            case "PENDING_DOCUMENTS" -> "Su solicitud requiere documentos adicionales para continuar con el proceso.";
            case "IN_PROGRESS" -> "Su solicitud está en proceso. Puede incluir entrevistas o evaluaciones.";
            case "APPROVED" -> "¡Felicidades! Su solicitud ha sido aprobada. Pronto recibirá información sobre los siguientes pasos.";
            case "REJECTED" -> "Su solicitud no fue aprobada en esta ocasión. Puede contactar al equipo de admisiones para más información.";
            case "CANCELLED" -> "Su solicitud ha sido cancelada.";
            case "WAITLISTED" -> "Su solicitud está en lista de espera. Le notificaremos si hay disponibilidad.";
            default -> "Estado de solicitud: " + statusCode;
        };
    }

    /**
     * Gets timeline description for status changes.
     */
    private String getTimelineDescription(String statusCode) {
        if (statusCode == null || statusCode.isEmpty()) {
            return "Estado actualizado";
        }
        
        return switch (statusCode) {
            case "DRAFT" -> "Solicitud creada";
            case "SUBMITTED" -> "Su solicitud fue enviada exitosamente";
            case "UNDER_REVIEW" -> "Solicitud en proceso de revisión";
            case "PENDING_REVIEW" -> "Solicitud en proceso de revisión";
            case "PENDING_DOCUMENTS" -> "Se requieren documentos adicionales";
            case "IN_PROGRESS" -> "Proceso en curso - Evaluaciones o entrevistas";
            case "APPROVED" -> "Solicitud aprobada";
            case "REJECTED" -> "Solicitud no aprobada";
            case "CANCELLED" -> "Solicitud cancelada";
            case "WAITLISTED" -> "Solicitud en lista de espera";
            default -> "Estado cambiado a " + getStatusLabel(statusCode);
        };
    }

    /**
     * Determines if the application can be edited based on current status.
     */
    private Boolean canEditApplication(String statusCode) {
        return "DRAFT".equals(statusCode) || "PENDING_DOCUMENTS".equals(statusCode);
    }

    /**
     * Determines if the application can be deleted based on current status.
     */
    private Boolean canDeleteApplication(String statusCode) {
        return "DRAFT".equals(statusCode);
    }
}
