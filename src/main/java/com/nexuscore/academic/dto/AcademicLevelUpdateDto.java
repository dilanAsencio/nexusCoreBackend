package com.nexuscore.academic.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for updating academic level information.
 * Contains all fields that can be updated for an academic level.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AcademicLevelUpdateDto {

    @Size(min = 2, max = 50, message = "Code must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Code must contain only uppercase letters, numbers, underscores and hyphens")
    private String code;

    @Size(min = 2, max = 255, message = "Name must be between 2 and 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Size(max = 100, message = "Periodo académico must not exceed 100 characters")
    private String periodoAcademico;

    @Min(value = 0, message = "Minimum age must be at least 0")
    @Max(value = 25, message = "Minimum age cannot exceed 25")
    private Integer minAge;

    @Min(value = 0, message = "Maximum age must be at least 0")
    @Max(value = 25, message = "Maximum age cannot exceed 25")
    private Integer maxAge;

    @NotNull(message = "Grade order is required")
    @Min(value = 1, message = "Grade order must be at least 1")
    @Max(value = 20, message = "Grade order cannot exceed 20")
    private Integer gradeOrder;

    private Boolean isActive;

    /**
     * Custom fields specific to the tenant stored as JSON.
     * Allows flexibility for each institution to add its own fields.
     */
    private Map<String, Object> customFields;

    /**
     * Validates that minAge is not greater than maxAge when both are provided.
     */
    public boolean isValidAgeRange() {
        if (minAge != null && maxAge != null) {
            return minAge <= maxAge;
        }
        return true;
    }
}
