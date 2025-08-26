package com.nexuscore.academic.exception;

import java.util.UUID;

/**
 * Exception thrown when an academic grade with duplicate data is found
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class DuplicateAcademicGradeException extends RuntimeException {

    private final String duplicateField;
    private final String duplicateValue;
    private final UUID tenantId;

    public DuplicateAcademicGradeException(String duplicateField, String duplicateValue, UUID tenantId) {
        super("Ya existe un grado académico con " + duplicateField + ": " + duplicateValue + 
              " en el tenant: " + tenantId);
        this.duplicateField = duplicateField;
        this.duplicateValue = duplicateValue;
        this.tenantId = tenantId;
    }

    public DuplicateAcademicGradeException(String duplicateField, Integer duplicateValue, UUID tenantId) {
        super("Ya existe un grado académico con " + duplicateField + ": " + duplicateValue + 
              " en el tenant: " + tenantId);
        this.duplicateField = duplicateField;
        this.duplicateValue = duplicateValue.toString();
        this.tenantId = tenantId;
    }

    public DuplicateAcademicGradeException(String duplicateField, String duplicateValue, UUID tenantId, String message) {
        super(message);
        this.duplicateField = duplicateField;
        this.duplicateValue = duplicateValue;
        this.tenantId = tenantId;
    }

    public DuplicateAcademicGradeException(String duplicateField, String duplicateValue, UUID tenantId, String message, Throwable cause) {
        super(message, cause);
        this.duplicateField = duplicateField;
        this.duplicateValue = duplicateValue;
        this.tenantId = tenantId;
    }

    public String getDuplicateField() {
        return duplicateField;
    }

    public String getDuplicateValue() {
        return duplicateValue;
    }

    public UUID getTenantId() {
        return tenantId;
    }
}
