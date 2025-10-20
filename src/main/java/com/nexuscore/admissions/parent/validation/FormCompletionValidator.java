package com.nexuscore.admissions.parent.validation;

import com.nexuscore.admissions.parent.dto.*;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;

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
@UtilityClass
public class FormCompletionValidator {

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
