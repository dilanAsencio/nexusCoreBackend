package com.nexuscore.admission.enums;

/**
 * Enum representing the different status codes for admission applications.
 * 
 * These codes must match EXACTLY the 'code' field in the StatusEntity table.
 * Used for type-safe status checking throughout the application.
 * 
 * The lifecycle of an admission application typically follows this flow:
 * DRAFT → SUBMITTED → PENDING_REVIEW → [PENDING_DOCUMENTS] → [REQUIRES_ADDITIONAL_INFO] → IN_PROGRESS → APPROVED/REJECTED
 * 
 * At any point before approval/rejection, the application can be CANCELLED.
 * 
 * @author NexusCore Development Team
 * @version 1.1
 * @since 2025-10-15
 */
public enum AdmissionApplicationStatusCode {
    /**
     * Application has been created but not yet completed.
     * Parent can edit and complete the form.
     */
    DRAFT("DRAFT"),
    
    /**
     * Application has been submitted and is awaiting review.
     * Parent cannot edit unless moved back to DRAFT or PENDING_DOCUMENTS.
     */
    SUBMITTED("SUBMITTED"),
    
    /**
     * Application is currently being reviewed by admissions staff.
     */
    PENDING_REVIEW("PENDING_REVIEW"),
    
    /**
     * Application requires additional documents to be uploaded.
     * Parent can edit and upload missing documents.
     */
    PENDING_DOCUMENTS("PENDING_DOCUMENTS"),
    
    /**
     * Application is in progress - interviews or evaluations in process.
     */
    IN_PROGRESS("IN_PROGRESS"),
    
    /**
     * Application requires additional information from the parent.
     * Parent can edit and update the form with requested information.
     */
    REQUIRES_ADDITIONAL_INFO("REQUIRES_ADDITIONAL_INFO"),
    
    /**
     * Application has been approved.
     * Final status - no further changes allowed.
     */
    APPROVED("APPROVED"),
    
    /**
     * Application has been rejected.
     * Final status - no further changes allowed.
     */
    REJECTED("REJECTED"),
    
    /**
     * Application has been cancelled by the parent or system.
     * Final status - no further changes allowed.
     */
    CANCELLED("CANCELLED");

    private final String code;

    AdmissionApplicationStatusCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * Gets enum from string code.
     * 
     * @param code the status code
     * @return the matching enum value
     * @throws IllegalArgumentException if code doesn't match any enum
     */
    public static AdmissionApplicationStatusCode fromCode(String code) {
        for (AdmissionApplicationStatusCode status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status code: " + code);
    }

    /**
     * Checks if an application in this status can be edited.
     * 
     * @return true if the application can be edited
     */
    public boolean canEdit() {
        return this == DRAFT || this == PENDING_DOCUMENTS || this == REQUIRES_ADDITIONAL_INFO;
    }

    /**
     * Checks if an application in this status can be submitted.
     * 
     * @return true if the application can be submitted
     */
    public boolean canSubmit() {
        return this == DRAFT;
    }

    /**
     * Checks if an application in this status can be cancelled.
     * 
     * @return true if the application can be cancelled
     */
    public boolean canCancel() {
        return this == DRAFT || this == SUBMITTED || this == PENDING_DOCUMENTS;
    }

    /**
     * Gets the human-readable label in Spanish.
     * 
     * @return the Spanish label for this status
     */
    public String getLabel() {
        return switch (this) {
            case DRAFT -> "Borrador";
            case SUBMITTED -> "Enviada";
            case PENDING_REVIEW -> "En Revisión";
            case PENDING_DOCUMENTS -> "Documentos Pendientes";
            case IN_PROGRESS -> "En Proceso";
            case REQUIRES_ADDITIONAL_INFO -> "Requiere Información Adicional";
            case APPROVED -> "Aprobada";
            case REJECTED -> "Rechazada";
            case CANCELLED -> "Cancelada";
        };
    }

    /**
     * Checks if this is a final status (no further changes allowed).
     * 
     * @return true if this is a final status
     */
    public boolean isFinal() {
        return this == APPROVED || this == REJECTED || this == CANCELLED;
    }
}
