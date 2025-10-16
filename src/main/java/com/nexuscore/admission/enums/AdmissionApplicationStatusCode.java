package com.nexuscore.admission.enums;

/**
 * Enum representing the different status codes for admission applications.
 * 
 * These codes should match the 'code' field in the StatusEntity table.
 * Used for type-safe status checking throughout the application.
 * 
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-15
 */
public enum AdmissionApplicationStatusCode {
    /**
     * Application has been created but not yet completed
     */
    DRAFT("DRAFT"),
    
    /**
     * Application has been submitted and is awaiting review
     */
    SUBMITTED("SUBMITTED"),
    
    /**
     * Application is currently being reviewed by admissions staff
     */
    IN_REVIEW("IN_REVIEW"),
    
    /**
     * Application has been approved
     */
    APPROVED("APPROVED"),
    
    /**
     * Application has been rejected
     */
    REJECTED("REJECTED"),
    
    /**
     * Application has been cancelled by the parent or system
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
}
