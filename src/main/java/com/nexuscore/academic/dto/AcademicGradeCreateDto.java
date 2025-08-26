package com.nexuscore.academic.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for creating academic grades
 * 
 * Contains validation rules and business logic for academic grade creation.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicGradeCreateDto {

    @NotNull(message = "El ID del nivel académico es obligatorio")
    private UUID academicLevelId;

    @NotBlank(message = "El nombre del grado académico es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String description;

    @NotBlank(message = "El código del grado académico es obligatorio")
    @Size(min = 2, max = 50, message = "El código debe tener entre 2 y 50 caracteres")
    private String code;

    @NotNull(message = "El orden del grado es obligatorio")
    @Min(value = 0, message = "El orden del grado debe ser un número mayor o igual a 0")
    private Integer gradeOrder;

    @DecimalMin(value = "0.0", inclusive = true, message = "El precio debe ser mayor o igual a 0")
    private BigDecimal valor;

    @Positive(message = "La capacidad máxima debe ser un número positivo")
    private Integer maxCapacity;

    @Size(max = 50, message = "El estado no puede exceder 50 caracteres")
    private String status;

    private Boolean enrollmentOpen;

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
        return academicLevelId != null &&
               name != null && !name.trim().isEmpty() &&
               code != null && !code.trim().isEmpty() &&
               gradeOrder != null && gradeOrder >= 0 &&
               (maxCapacity == null || maxCapacity > 0) &&
               (valor == null || valor.compareTo(BigDecimal.ZERO) >= 0);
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
     * Gets the default max capacity if not specified
     * 
     * @return Default max capacity (30)
     */
    public Integer getDefaultMaxCapacity() {
        return maxCapacity != null ? maxCapacity : 30;
    }

    /**
     * Gets the default enrollment open status if not specified
     * 
     * @return Default enrollment open status (true)
     */
    public Boolean getDefaultEnrollmentOpen() {
        return enrollmentOpen != null ? enrollmentOpen : true;
    }

    /**
     * Gets the default status if not specified
     * 
     * @return Default status ("active")
     */
    public String getDefaultStatus() {
        return status != null ? status : "active";
    }
}
