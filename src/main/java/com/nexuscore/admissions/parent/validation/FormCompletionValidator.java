package com.nexuscore.admissions.parent.validation;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.admission.model.AdmissionProcessDocument;
import com.nexuscore.admissions.parent.dto.*;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utilidad para calcular la completitud del formulario de admisión.
 * <p>
 * Esta clase evalúa todas las secciones del formulario y calcula
 * el porcentaje de campos obligatorios que han sido completados.
 * </p>
 * 
 * @author NexusCore Team
 * @version 1.0
 * @since 2024-10
 */
@Slf4j
@UtilityClass
public class FormCompletionValidator {


    /**
     * Calcula el porcentaje de completitud basado directamente en las entidades JPA.
     *
     * @param application La entidad AdmissionApplication (asumiendo relaciones cargadas).
     * @param requiredDocumentTypes Lista de entidades AdmissionProcessDocument requeridas.
     * @param uploadedDocumentTypes Lista de entidades AdmissionDocument subidas.
     * @return Porcentaje de completitud (0-100)
     */
    public static Integer calculateCompletionPercentageEntity(
            AdmissionApplication application,
            List<AdmissionProcessDocument> requiredDocumentTypes,
            List<AdmissionDocument> uploadedDocumentTypes) {

        int totalFields = 0;
        int completedFields = 0;

        totalFields += 5;
        if (isNotBlank(application.getAspirantFirstName())) completedFields++;
        if (isNotBlank(application.getAspirantLastName())) completedFields++;
        if (application.getAspirantDocumentType() != null) completedFields++;
        if (isNotBlank(application.getAspirantDocumentNumber())) completedFields++;
        if (application.getAspirantDateOfBirth() != null) completedFields++;

        totalFields += 3;
        if (application.getParentUser() != null) {
            if (isNotBlank(application.getParentFirstName())) completedFields++;
            if (isNotBlank(application.getParentLastName())) completedFields++;
            if (isNotBlank(application.getParentEmail())) completedFields++;
        }

        totalFields += 3;
        if (application.getEmergencyContactName() != null ||
                application.getEmergencyContactRelationship() != null ||
                application.getEmergencyContactPhone() != null) {

            if (isNotBlank(application.getEmergencyContactName())) completedFields++;
            if (isNotBlank(application.getEmergencyContactRelationship())) completedFields++;
            if (isNotBlank(application.getEmergencyContactPhone())) completedFields++;
        }

        totalFields += 1;
        if (isNotBlank(application.getHowDidYouKnow())) completedFields++;

        // 5. Validar Documentos
        if (requiredDocumentTypes != null && !requiredDocumentTypes.isEmpty()) {
            totalFields += requiredDocumentTypes.size();

            if (uploadedDocumentTypes != null && !uploadedDocumentTypes.isEmpty()) {
                List<String> uploadedNames = uploadedDocumentTypes.stream()
                        .map(doc -> doc.getDocumentType().getName())
                        .collect(Collectors.toList());

                for (AdmissionProcessDocument requiredDoc : requiredDocumentTypes) {
                    String requiredName = requiredDoc.getDocumentType().getName();
                    if (uploadedNames.contains(requiredName)) {
                        completedFields++;
                    }
                }
            }
        }

        if (totalFields == 0) return 0;
        log.info("completedFields : {}", completedFields);
        log.info("totalFields : {}", totalFields);
        return (int) Math.round((completedFields * 100.0) / totalFields);
    }

    /**
     * Obtiene la lista de campos faltantes basado directamente en las entidades JPA.
     *
     * @param application La entidad AdmissionApplication.
     * @param requiredDocumentTypes Lista de entidades AdmissionProcessDocument requeridas.
     * @param uploadedDocumentTypes Lista de entidades AdmissionDocument subidas.
     * @return Lista de campos faltantes en formato dot notation.
     */
    public static List<String> getMissingFieldsEntity(
            AdmissionApplication application,
            List<AdmissionProcessDocument> requiredDocumentTypes,
            List<AdmissionDocument> uploadedDocumentTypes) {

        List<String> missingFields = new ArrayList<>();

        if (application.getAspirantFirstName() == null) {
            missingFields.add("aspirant");
        } else {
            if (!isNotBlank(application.getAspirantFirstName())) missingFields.add("aspirant.firstName");
            if (!isNotBlank(application.getAspirantLastName())) missingFields.add("aspirant.lastName");
            if (application.getAspirantDocumentType() == null) missingFields.add("aspirant.documentType");
            if (!isNotBlank(application.getAspirantDocumentNumber())) missingFields.add("aspirant.documentNumber");
            if (application.getAspirantDateOfBirth() == null) missingFields.add("aspirant.dateOfBirth");
        }

        if (application.getParentUser() == null) {
            missingFields.add("parent");
        } else {
            if (!isNotBlank(application.getParentFirstName())) missingFields.add("parent.firstName");
            if (!isNotBlank(application.getParentLastName())) missingFields.add("parent.lastName");
            if (!isNotBlank(application.getParentEmail())) missingFields.add("parent.email");
        }

        if (application.getEmergencyContactName() == null &&
                application.getEmergencyContactRelationship() == null &&
                application.getEmergencyContactPhone() == null) {
            missingFields.add("emergencyContact");
        } else {
            if (!isNotBlank(application.getEmergencyContactName())) missingFields.add("emergencyContact.fullName");
            if (!isNotBlank(application.getEmergencyContactRelationship())) missingFields.add("emergencyContact.relationship");
            if (!isNotBlank(application.getEmergencyContactPhone())) missingFields.add("emergencyContact.phone");
        }

        if (!isNotBlank(application.getHowDidYouKnow())) {
            missingFields.add("howDidYouKnow");
        }

        if (requiredDocumentTypes != null && !requiredDocumentTypes.isEmpty()) {
            List<String> uploadedNames = new ArrayList<>();
            if(uploadedDocumentTypes != null) {
                uploadedNames = uploadedDocumentTypes.stream()
                        .map(doc -> doc.getDocumentType().getName())
                        .collect(Collectors.toList());
            }

            for (AdmissionProcessDocument requiredDoc : requiredDocumentTypes) {
                String requiredName = requiredDoc.getDocumentType().getName();
                if (!uploadedNames.contains(requiredName)) {
                    missingFields.add("documents." + requiredName);
                }
            }
        }

        return missingFields;
    }

    /**
     * Verifica si el formulario está 100% completo basado en entidades JPA.
     */
    public static boolean isCompleteEntity(
            AdmissionApplication application,
            List<AdmissionProcessDocument> requiredDocumentTypes,
            List<AdmissionDocument> uploadedDocumentTypes) {

        return getMissingFieldsEntity(application, requiredDocumentTypes, uploadedDocumentTypes).isEmpty();
    }

    /**
     * Calcula el porcentaje de completitud del formulario.
     * 
     * @param request DTO con la información del formulario
     * @param requiredDocumentTypes Lista de tipos de documentos requeridos
     * @param uploadedDocumentTypes Lista de tipos de documentos ya cargados
     * @return Porcentaje de completitud (0-100)
     */
    public static Integer calculateCompletionPercentage(
            UpdateAdmissionApplicationRequestDTO request,
            List<String> requiredDocumentTypes,
            List<String> uploadedDocumentTypes) {
        
        int totalFields = 0;
        int completedFields = 0;
        
        if (request.getAspirant() != null) {
            UpdateAdmissionApplicationRequestDTO.AspirantDTO aspirant = request.getAspirant();
            totalFields += 5;
            
            if (isNotBlank(aspirant.getFirstName())) completedFields++;
            if (isNotBlank(aspirant.getLastName())) completedFields++;
            if (isNotBlank(aspirant.getDocumentType())) completedFields++;
            if (isNotBlank(aspirant.getDocumentNumber())) completedFields++;
            if (aspirant.getDateOfBirth() != null) completedFields++;
        } else {
            totalFields += 5;
        }
        
        if (request.getParent() != null) {
            UpdateAdmissionApplicationRequestDTO.ParentDTO parent = request.getParent();
            totalFields += 3;

            if (isNotBlank(parent.getFirstName())) completedFields++;
            if (isNotBlank(parent.getLastName())) completedFields++;
            if (isNotBlank(parent.getEmail())) completedFields++;
        } else {
            totalFields += 3;
        }
        
        if (request.getEmergencyContact() != null) {
            UpdateAdmissionApplicationRequestDTO.EmergencyContactDTO contact = request.getEmergencyContact();
            totalFields += 3;

            if (isNotBlank(contact.getFullName())) completedFields++;
            if (isNotBlank(contact.getRelationship())) completedFields++;
            if (isNotBlank(contact.getPhone())) completedFields++;
        } else {
            totalFields += 3;
        }
        
        totalFields += 1;
        if (isNotBlank(request.getHowDidYouKnow())) completedFields++;
        
        if (requiredDocumentTypes != null && !requiredDocumentTypes.isEmpty()) {
            totalFields += requiredDocumentTypes.size();
            if (uploadedDocumentTypes != null) {
                for (String requiredType : requiredDocumentTypes) {
                    if (uploadedDocumentTypes.contains(requiredType)) {
                        completedFields++;
                    }
                }
            }
        }
        
        if (totalFields == 0) return 0;
        return (int) Math.round((completedFields * 100.0) / totalFields);
    }

    /**
     * Obtiene la lista de campos faltantes.
     * 
     * @param request DTO con la información del formulario
     * @param requiredDocumentTypes Lista de tipos de documentos requeridos
     * @param uploadedDocumentTypes Lista de tipos de documentos ya cargados
     * @return Lista de campos faltantes en formato dot notation
     */
    public static List<String> getMissingFields(
            UpdateAdmissionApplicationRequestDTO request,
            List<String> requiredDocumentTypes,
            List<String> uploadedDocumentTypes) {
        
        List<String> missingFields = new ArrayList<>();
        
        if (request.getAspirant() == null) {
            missingFields.add("aspirant");
        } else {
            UpdateAdmissionApplicationRequestDTO.AspirantDTO aspirant = request.getAspirant();
            if (!isNotBlank(aspirant.getFirstName())) missingFields.add("aspirant.firstName");
            if (!isNotBlank(aspirant.getLastName())) missingFields.add("aspirant.lastName");
            if (!isNotBlank(aspirant.getDocumentType())) missingFields.add("aspirant.documentType");
            if (!isNotBlank(aspirant.getDocumentNumber())) missingFields.add("aspirant.documentNumber");
            if (aspirant.getDateOfBirth() == null) missingFields.add("aspirant.dateOfBirth");
        }
        
        if (request.getParent() == null) {
            missingFields.add("parent");
        } else {
            UpdateAdmissionApplicationRequestDTO.ParentDTO parent = request.getParent();
            if (!isNotBlank(parent.getFirstName())) missingFields.add("parent.firstName");
            if (!isNotBlank(parent.getLastName())) missingFields.add("parent.lastName");
            if (!isNotBlank(parent.getEmail())) missingFields.add("parent.email");
        }
        
        if (request.getEmergencyContact() == null) {
            missingFields.add("emergencyContact");
        } else {
            UpdateAdmissionApplicationRequestDTO.EmergencyContactDTO contact = request.getEmergencyContact();
            if (!isNotBlank(contact.getFullName())) missingFields.add("emergencyContact.fullName");
            if (!isNotBlank(contact.getRelationship())) missingFields.add("emergencyContact.relationship");
            if (!isNotBlank(contact.getPhone())) missingFields.add("emergencyContact.phone");
        }
        
        if (!isNotBlank(request.getHowDidYouKnow())) {
            missingFields.add("howDidYouKnow");
        }
        
        if (requiredDocumentTypes != null && uploadedDocumentTypes != null) {
            for (String requiredType : requiredDocumentTypes) {
                if (!uploadedDocumentTypes.contains(requiredType)) {
                    missingFields.add("documents." + requiredType);
                }
            }
        }
        
        return missingFields;
    }

    /**
     * Verifica si el formulario está 100% completo.
     * 
     * @param request DTO con la información del formulario
     * @param requiredDocumentTypes Lista de tipos de documentos requeridos
     * @param uploadedDocumentTypes Lista de tipos de documentos ya cargados
     * @return true si está completo al 100%, false en caso contrario
     */
    public static boolean isComplete(
            UpdateAdmissionApplicationRequestDTO request,
            List<String> requiredDocumentTypes,
            List<String> uploadedDocumentTypes) {
        return calculateCompletionPercentage(request, requiredDocumentTypes, uploadedDocumentTypes) == 100;
    }

    /**
     * Verifica si una cadena no está en blanco.
     * 
     * @param value Cadena a verificar
     * @return true si la cadena no es null y no está vacía después de trim
     */
    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
