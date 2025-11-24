package com.nexuscore.academic.dto.dict;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for creating a new certification level dictionary entry.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para crear un nivel de certificación")
public class CertificationLevelDictCreateDto {

    @Schema(description = "Código único del nivel de certificación", example = "DP", required = true)
    @NotBlank(message = "El código del nivel de certificación es obligatorio")
    @Size(min = 2, max = 50, message = "El código debe tener entre 2 y 50 caracteres")
    private String code;

    @Schema(description = "Nombre del nivel de certificación", example = "Diploma Programme", required = true)
    @NotBlank(message = "El nombre del nivel de certificación es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Schema(description = "Descripción del nivel de certificación", example = "Programa del Diploma (16-19 años)")
    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String description;

    @Schema(description = "ID del tipo de programa al que pertenece", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "El ID del tipo de programa es obligatorio")
    private UUID programTypeId;

    /**
     * Sanitizes the code by trimming and converting to uppercase
     */
    public String getSanitizedCode() {
        return code != null ? code.trim().toUpperCase() : null;
    }

    /**
     * Sanitizes the name by trimming
     */
    public String getSanitizedName() {
        return name != null ? name.trim() : null;
    }

    /**
     * Sanitizes the description by trimming
     */
    public String getSanitizedDescription() {
        return description != null ? description.trim() : null;
    }

    /**
     * Validates that the DTO has all required fields
     */
    public boolean isValid() {
        return code != null && !code.trim().isEmpty()
                && name != null && !name.trim().isEmpty()
                && programTypeId != null;
    }
}

