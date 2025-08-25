package com.nexuscore.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * DTO for creating academic levels
 * 
 * Contains validation rules and business logic for academic level creation.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicLevelCreateDto {

    @NotNull(message = "El ID de la sede del campus es obligatorio")
    private UUID campusBranchId;

    @NotBlank(message = "El nombre del nivel académico es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String description;

    @NotBlank(message = "El código del nivel académico es obligatorio")
    @Size(min = 2, max = 50, message = "El código debe tener entre 2 y 50 caracteres")
    private String code;

    @NotNull(message = "El orden del nivel es obligatorio")
    @Positive(message = "El orden del nivel debe ser un número positivo")
    private Integer levelOrder;

    @Size(max = 100, message = "El período académico no puede exceder 100 caracteres")
    private String periodoAcademico;

    @Size(max = 50, message = "El estado no puede exceder 50 caracteres")
    private String status;

    /**
     * Custom fields specific to the tenant stored as JSON.
     * Allows flexibility for each institution to add its own fields.
     */
    private Map<String, Object> customFields;

    /**
     * Validates the DTO data
     * 
     * @return true if the DTO is valid
     */
    public boolean isValid() {
        return campusBranchId != null &&
               name != null && !name.trim().isEmpty() &&
               code != null && !code.trim().isEmpty() &&
               levelOrder != null && levelOrder > 0;
    }

    /**
     * Gets a sanitized version of the name
     * 
     * @return Trimmed name
     */
    public String getSanitizedName() {
        return name != null ? name.trim() : null;
    }

    /**
     * Gets a sanitized version of the code
     * 
     * @return Uppercase trimmed code
     */
    public String getSanitizedCode() {
        return code != null ? code.trim().toUpperCase() : null;
    }

    /**
     * Gets a sanitized version of the description
     * 
     * @return Trimmed description or null
     */
    public String getSanitizedDescription() {
        return description != null ? description.trim() : null;
    }

    /**
     * Gets a sanitized version of the periodo academico
     * 
     * @return Trimmed periodo academico or null
     */
    public String getSanitizedPeriodoAcademico() {
        return periodoAcademico != null ? periodoAcademico.trim() : null;
    }
}
