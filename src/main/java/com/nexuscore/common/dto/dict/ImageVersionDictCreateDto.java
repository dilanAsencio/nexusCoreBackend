package com.nexuscore.common.dto.dict;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for creating a new image version dictionary entry.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para crear una versión de imagen")
public class ImageVersionDictCreateDto {

    @Schema(description = "Código único de la versión", example = "ORIGINAL", required = true)
    @NotBlank(message = "El código de la versión es obligatorio")
    @Size(min = 2, max = 50, message = "El código debe tener entre 2 y 50 caracteres")
    private String code;

    @Schema(description = "Nombre de la versión", example = "Original", required = true)
    @NotBlank(message = "El nombre de la versión es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Schema(description = "Descripción de la versión", example = "Versión original sin procesamiento")
    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String description;

    @Schema(description = "Ancho en píxeles (NULL significa sin redimensionar)", example = "1920")
    @Positive(message = "El ancho debe ser un número positivo")
    private Integer width;

    @Schema(description = "Alto en píxeles (NULL significa sin redimensionar)", example = "1080")
    @Positive(message = "El alto debe ser un número positivo")
    private Integer height;

    @Schema(description = "Calidad de compresión (0.1 a 1.0)", example = "0.85")
    @DecimalMin(value = "0.1", message = "La calidad debe ser al menos 0.1")
    @DecimalMax(value = "1.0", message = "La calidad no puede ser mayor a 1.0")
    private BigDecimal quality;

    @Schema(description = "Formato de salida", example = "JPEG")
    @Size(max = 10, message = "El formato no puede superar los 10 caracteres")
    private String format;

    @Schema(description = "ID del estado", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "El estado es obligatorio")
    private UUID statusId;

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
                && statusId != null;
    }
}

