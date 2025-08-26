package com.nexuscore.academic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for academic level responses
 * 
 * Contains all the information needed to display academic levels
 * in the frontend, including audit information.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicLevelResponseDto {

    private UUID id;
    private UUID tenantId;
    private UUID campusBranchId;
    private String name;
    private String description;
    private String code;
    private Integer levelOrder;
    private String periodoAcademico;
    private String status;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
    private UUID updatedBy;
    private Map<String, Object> customFields;

    /**
     * Gets a display name for the academic level
     * 
     * @return Formatted display name
     */
    public String getDisplayName() {
        return String.format("%s (%s)", name, code);
    }

    /**
     * Checks if the academic level is active
     * 
     * @return true if the level is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * Gets a summary of the academic level
     * 
     * @return Summary string
     */
    public String getSummary() {
        return String.format("Nivel %d: %s - %s", levelOrder, name, code);
    }
}
