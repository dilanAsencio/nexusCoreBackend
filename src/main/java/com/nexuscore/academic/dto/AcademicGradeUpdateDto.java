package com.nexuscore.academic.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for updating academic grades
 * 
 * Contains validation rules and business logic for academic grade updates.
 * All fields are optional for partial updates.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicGradeUpdateDto {

    private UUID academicLevelId;

    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String description;

    @Size(min = 2, max = 50, message = "El código debe tener entre 2 y 50 caracteres")
    private String code;

    @Min(value = 0, message = "El orden del grado debe ser un número mayor o igual a 0")
    private Integer gradeOrder;

    @DecimalMin(value = "0.0", inclusive = true, message = "El precio debe ser mayor o igual a 0")
    private BigDecimal valor;

    @Min(value = 1, message = "La capacidad máxima debe ser al menos 1")
    private Integer maxCapacity;

    @Size(max = 50, message = "El estado no puede exceder 50 caracteres")
    private String status;

    private Boolean enrollmentOpen;

    private Boolean isActive;

    /**
     * Custom fields specific to the tenant stored as JSON.
     * Allows flexibility for each institution to add its own fields.
     */
    private Map<String, Object> customFields;

    /**
     * Validates the DTO data for updates
     * 
     * @return true if the DTO is valid
     */
    public boolean isValid() {
        return (name == null || !name.trim().isEmpty()) &&
               (code == null || !code.trim().isEmpty()) &&
               (gradeOrder == null || gradeOrder >= 0) &&
               (maxCapacity == null || maxCapacity > 0) &&
               (valor == null || valor.compareTo(BigDecimal.ZERO) >= 0);
    }

    /**
     * Gets a sanitized version of the name
     * 
     * @return Trimmed name or null
     */
    public String getSanitizedName() {
        return name != null ? name.trim() : null;
    }

    /**
     * Gets a sanitized version of the code
     * 
     * @return Uppercase trimmed code or null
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
     * Checks if any field is being updated
     * 
     * @return true if at least one field is being updated
     */
    public boolean hasUpdates() {
        return academicLevelId != null ||
               getSanitizedName() != null ||
               getSanitizedDescription() != null ||
               getSanitizedCode() != null ||
               gradeOrder != null ||
               valor != null ||
               maxCapacity != null ||
               status != null ||
               enrollmentOpen != null ||
               isActive != null ||
               customFields != null;
    }
}
