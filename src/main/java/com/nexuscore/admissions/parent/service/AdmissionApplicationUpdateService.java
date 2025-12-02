package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.model.DocumentType;
import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.admission.model.AdmissionProcessDocument;
import com.nexuscore.admission.model.AdmissionStatusHistory;
import com.nexuscore.admission.repository.DocumentTypeRepository;
import com.nexuscore.admission.repository.AdmissionDocumentRepository;
import com.nexuscore.admission.repository.AdmissionProcessDocumentRepository;
import com.nexuscore.admission.repository.AdmissionStatusHistoryRepository;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.admissions.parent.dto.*;
import com.nexuscore.admissions.parent.validation.*;
import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.exception.InvalidOperationException;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio para actualizar solicitudes de admisión.
 * <p>
 * Maneja toda la lógica de negocio relacionada con la actualización
 * del formulario de admisión, incluyendo validaciones, mapeo de datos,
 * cálculos automáticos y persistencia.
 * </p>
 * 
 * @author NexusCore Team
 * @version 1.0
 * @since 2024-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdmissionApplicationUpdateService {

    private final AdmissionApplicationRepository applicationRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final AdmissionDocumentRepository documentRepository;
    private final AdmissionProcessDocumentRepository admissionProcessDocumentRepository;
    private final StatusRepository statusRepository;
    private final AdmissionStatusHistoryRepository statusHistoryRepository;

    /**
     * Actualiza una solicitud de admisión existente.
     * <p>
     * Este método maneja tanto el guardado como borrador (sin validaciones completas)
     * como el guardado completo con todas las validaciones.
     * </p>
     * 
     * @param applicationId ID de la solicitud a actualizar
     * @param request DTO con los datos actualizados del formulario
     * @param currentUserId ID del usuario padre autenticado
     * @return DTO de respuesta con estado actualizado y progreso
     * @throws ResourceNotFoundException si la solicitud no existe
     * @throws InvalidOperationException si el usuario no es dueño de la solicitud o el estado no permite edición
     */
    @Transactional
    public UpdateAdmissionApplicationResponseDTO updateApplication(
            UUID applicationId,
            UpdateAdmissionApplicationRequestDTO request,
            UUID currentUserId) {

        log.info("Actualizando solicitud de admisión: {}", applicationId);

        AdmissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Solicitud de admisión no encontrada con ID: " + applicationId,
                        ErrorCode.NOT_FOUND));

        validateOwnership(application, currentUserId);
        validateStatus(application);
        validateTenant(application);

        // Si no es borrador, corre validaciones completas
        if (!Boolean.TRUE.equals(request.getSaveAsDraft())) {
            performFullValidations(request);
        }

        // Mapear datos del DTO a la entidad
        mapDtoToEntity(request, application);

        // Calcula y guarda la edad si hay fecha de nacimiento del aspirante
        if (application.getAspirantDateOfBirth() != null) {
            Integer age = AgeValidator.calculateAge(application.getAspirantDateOfBirth());
            log.debug("Edad calculada del aspirante: {} años", age);
        }

        // Obtener lista de documentos subidos y requeridos
        List<AdmissionDocument> uploadedDocuments =
                documentRepository.findByApplication_Id(application.getId());

        List<AdmissionProcessDocument> requiredDocuments =
                admissionProcessDocumentRepository.findByAdmissionProcess_IdAndIsRequiredTrue(
                        application.getAdmissionProcess().getId());

        // Mejorar el cálculo de completitud: Total y completados
        // Usamos el mismo método, pero registramos también los campos faltantes explícitamente
        Integer completionPercentage = 0;
        List<String> missingFields;
        try {
            completionPercentage = FormCompletionValidator.calculateCompletionPercentageEntity(
                    application, requiredDocuments, uploadedDocuments);

            missingFields = FormCompletionValidator.getMissingFieldsEntity(
                    application, requiredDocuments, uploadedDocuments);

            log.info("Completitud calculada: {}% - Campos faltantes: {}", completionPercentage, missingFields);

        } catch (Exception e) {
            log.error("Error calculando la completitud del formulario: {}", e.getMessage(), e);
            // En caso de error, evitar sobrescribir porcentaje anterior y continuar con cero y todos como faltantes
            missingFields = List.of("Error al calcular campos faltantes");
        }

        application.setCompletionPercentage(completionPercentage);

        // Si el estado actual es REQUIRES_ADDITIONAL_INFO, cambiar a PENDING_REVIEW
        String currentStatusCode = application.getStatus().getCode();
        if ("REQUIRES_ADDITIONAL_INFO".equals(currentStatusCode)) {
            log.info("Cambiando estado de REQUIRES_ADDITIONAL_INFO a PENDING_REVIEW para solicitud {}", applicationId);
            
            StatusEntity pendingReviewStatus = statusRepository.findByCode("PENDING_REVIEW")
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Estado PENDING_REVIEW no encontrado", ErrorCode.NOT_FOUND));
            
            StatusEntity previousStatus = application.getStatus();
            application.setStatus(pendingReviewStatus);
            
            // Limpiar el mensaje de información adicional
            application.setAdditionalInfoMessage(null);
            
            // Registrar en el historial de estados
            AdmissionStatusHistory statusHistory = AdmissionStatusHistory.builder()
                    .application(application)
                    .status(pendingReviewStatus)
                    .changedBy(application.getParentUser())
                    .comments("Solicitud actualizada por el padre después de solicitud de información adicional")
                    .changedAt(OffsetDateTime.now())
                    .build();
            statusHistoryRepository.save(statusHistory);
            
            log.info("Estado cambiado de {} a PENDING_REVIEW para solicitud {}", 
                    previousStatus.getCode(), applicationId);
        }

        // Auditoría
        application.setUpdatedAt(OffsetDateTime.now());
        application.setUpdatedBy(application.getParentUser());

        AdmissionApplication savedApplication = applicationRepository.save(application);

        log.info("Solicitud actualizada exitosamente: {} - Completitud: {}%", applicationId, completionPercentage);

        return mapEntityToResponse(savedApplication, completionPercentage, missingFields);
    }

    /**
     * Valida que el usuario actual sea el dueño de la solicitud.
     */
    private void validateOwnership(AdmissionApplication application, UUID currentUserId) {
        if (!application.getParentUser().getId().equals(currentUserId)) {
            log.warn("Usuario {} intentó acceder a solicitud {} que no le pertenece",
                    currentUserId, application.getId());
            throw new InvalidOperationException("No tiene permisos para modificar esta solicitud");
        }
    }

    /**
     * Valida que el estado de la solicitud permita edición.
     */
    private void validateStatus(AdmissionApplication application) {
        String statusCode = application.getStatus().getCode();
        
        if (!"DRAFT".equals(statusCode) 
                && !"PENDING_DOCUMENTS".equals(statusCode)
                && !"REQUIRES_ADDITIONAL_INFO".equals(statusCode)) {
            throw new InvalidOperationException(
                "No se puede editar una solicitud en estado: " + statusCode);
        }
    }

    /**
     * Valida que la solicitud pertenezca al tenant actual.
     */
    private void validateTenant(AdmissionApplication application) {
        UUID currentTenantId = TenantContext.getTenantId();
        if (!application.getTenantId().equals(currentTenantId)) {
            throw new InvalidOperationException("La solicitud no pertenece a su institución");
        }
    }

    /**
     * Realiza validaciones completas cuando NO es borrador.
     */
    private void performFullValidations(UpdateAdmissionApplicationRequestDTO request) {
        
        if (request.getAspirant() != null && request.getAspirant().getDateOfBirth() != null) {
            if (request.getAspirant().getDateOfBirth().isAfter(java.time.LocalDate.now())) {
                throw new InvalidOperationException("La fecha de nacimiento no puede ser futura");
            }
        }
    }

    /**
     * Mapea el DTO de request a la entidad.
     */
    private void mapDtoToEntity(UpdateAdmissionApplicationRequestDTO request, AdmissionApplication entity) {
        
        if (request.getAspirant() != null) {
            UpdateAdmissionApplicationRequestDTO.AspirantDTO aspirant = request.getAspirant();
            entity.setAspirantFirstName(aspirant.getFirstName());
            entity.setAspirantLastName(aspirant.getLastName());
            
             if (aspirant.getDocumentType() != null) {
                 DocumentType aspirantDocumentType = documentTypeRepository.findById(UUID.fromString(aspirant.getDocumentType()))
                         .orElseThrow(() -> new ResourceNotFoundException("No se encontró el tipo de documento del aspirante", ErrorCode.NOT_FOUND));
                 entity.setAspirantDocumentType(aspirantDocumentType);
             }
            
            entity.setAspirantDocumentNumber(aspirant.getDocumentNumber());
            entity.setAspirantDateOfBirth(aspirant.getDateOfBirth());
            entity.setAspirantGender(aspirant.getGender());
        }
        
        if (request.getParent() != null) {
            UpdateAdmissionApplicationRequestDTO.ParentDTO parent = request.getParent();
            entity.setParentFirstName(parent.getFirstName());
            entity.setParentLastName(parent.getLastName());
            entity.setParentRelationship(parent.getRelationship());
            
             if (parent.getDocumentType() != null) {
                 DocumentType aspirantDocumentType = documentTypeRepository.findById(UUID.fromString(parent.getDocumentType()))
                         .orElseThrow(() -> new ResourceNotFoundException("No se encontró el tipo de documento del padre", ErrorCode.NOT_FOUND));
                 entity.setAspirantDocumentType(aspirantDocumentType);
             }
            
            entity.setParentDocumentNumber(parent.getDocumentNumber());
            entity.setParentPhone(parent.getPhone());
            entity.setParentEmail(parent.getEmail());
            
            if (parent.getAddress() != null) {
                entity.setParentAddress(convertAddressToMap(parent.getAddress()));
            }
        }
        
        if (request.getEmergencyContact() != null) {
            UpdateAdmissionApplicationRequestDTO.EmergencyContactDTO contact = request.getEmergencyContact();
            entity.setEmergencyContactName(contact.getFullName());
            entity.setEmergencyContactRelationship(contact.getRelationship());
            entity.setEmergencyContactPhone(contact.getPhone());
        }
        
        // SECCIÓN INFORMACIÓN ADICIONAL
        entity.setSpecialConditions(request.getSpecialConditions());
        entity.setHowDidYouKnow(request.getHowDidYouKnow());
        entity.setObservations(request.getObservations());
        
        if (request.getAcceptTerms() != null) {
//            entity.setAcceptedTerms(request.getAcceptTerms());
            log.debug("Aceptación de términos actualizada: {}", request.getAcceptTerms());
        }
        
        if (request.getAcceptDataProcessing() != null) {
//            entity.setAcceptedDataProcessing(request.getAcceptDataProcessing());
            log.debug("Aceptación de tratamiento de datos actualizada: {}", request.getAcceptDataProcessing());
        }
    }

    /**
     * Mapea la entidad al DTO de respuesta.
     */
    private UpdateAdmissionApplicationResponseDTO mapEntityToResponse(
            AdmissionApplication entity,
            Integer completionPercentage,
            List<String> missingFields) {
        
        String statusCode = entity.getStatus().getCode();
        
        return UpdateAdmissionApplicationResponseDTO.builder()
                .applicationId(entity.getId())
                .applicationNumber(entity.getApplicationNumber())
                .status(statusCode)
                .statusLabel(getStatusLabel(statusCode))
                .completionPercentage(completionPercentage)
                .missingFields(missingFields)
                .updatedAt(entity.getUpdatedAt().toLocalDateTime())
                .createdAt(entity.getCreatedAt().toLocalDateTime())
                .submittedAt(entity.getSubmittedAt() != null ? entity.getSubmittedAt().toLocalDateTime() : null)
                .canEdit(canEdit(statusCode))
                .canSubmit(canSubmit(statusCode, completionPercentage))
                .canCancel(canCancel(statusCode))
                .message(buildSuccessMessage(completionPercentage))
                .build();
    }

    /**
     * Construye el mensaje de éxito apropiado.
     */
    private String buildSuccessMessage(Integer completionPercentage) {
        if (completionPercentage == 100) {
            return "Formulario guardado exitosamente. ¡Está completo y listo para enviar!";
        } else {
            return String.format("Formulario guardado exitosamente. Completitud: %d%%", completionPercentage);
        }
    }

    /**
     * Determina si se puede editar según el estado.
     */
    private boolean canEdit(String statusCode) {
        return "DRAFT".equals(statusCode) || "PENDING_DOCUMENTS".equals(statusCode);
    }

    /**
     * Determina si se puede enviar según estado y completitud.
     */
    private boolean canSubmit(String statusCode, Integer completionPercentage) {
        return "DRAFT".equals(statusCode) && completionPercentage == 100;
    }

    /**
     * Determina si se puede cancelar según el estado.
     */
    private boolean canCancel(String statusCode) {
        return "DRAFT".equals(statusCode) || 
               "SUBMITTED".equals(statusCode) || 
               "PENDING_DOCUMENTS".equals(statusCode);
    }

    /**
     * Obtiene la etiqueta legible del estado.
     */
    private String getStatusLabel(String statusCode) {
        return switch (statusCode) {
            case "DRAFT" -> "Borrador";
            case "SUBMITTED" -> "Enviada";
            case "PENDING_REVIEW" -> "En Revisión";
            case "PENDING_DOCUMENTS" -> "Documentos Pendientes";
            case "IN_PROGRESS" -> "En Proceso";
            case "APPROVED" -> "Aprobada";
            case "REJECTED" -> "Rechazada";
            case "CANCELLED" -> "Cancelada";
            default -> statusCode;
        };
    }

    /**
     * Convierte AddressDTO a Map<String, Object> para almacenar en JSONB.
     */
    private java.util.Map<String, Object> convertAddressToMap(UpdateAdmissionApplicationRequestDTO.ParentDTO.AddressDTO address) {
        java.util.Map<String, Object> addressMap = new java.util.HashMap<>();
        if (address.getStreet() != null) addressMap.put("street", address.getStreet());
        if (address.getNeighborhood() != null) addressMap.put("neighborhood", address.getNeighborhood());
        if (address.getCity() != null) addressMap.put("city", address.getCity());
        if (address.getDepartment() != null) addressMap.put("department", address.getDepartment());
        if (address.getPostalCode() != null) addressMap.put("postalCode", address.getPostalCode());
        return addressMap;
    }
}
