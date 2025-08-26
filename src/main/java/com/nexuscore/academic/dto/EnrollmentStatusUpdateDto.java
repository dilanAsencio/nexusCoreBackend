package com.nexuscore.academic.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating enrollment status
 * 
 * Contains validation rules for updating enrollment status of academic grades.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentStatusUpdateDto {

    @NotNull(message = "El estado de matrícula es obligatorio")
    private Boolean enrollmentOpen;

    private String reason;

    /**
     * Validates the DTO data
     * 
     * @return true if the DTO is valid
     */
    public boolean isValid() {
        return enrollmentOpen != null;
    }

    /**
     * Gets a sanitized version of the reason
     * 
     * @return Trimmed reason or null
     */
    public String getSanitizedReason() {
        return reason != null ? reason.trim() : null;
    }
}
