package com.nexuscore.common.dto.dict;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for updating an image category dictionary entry.
 * All fields are optional - only provided fields will be updated.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para actualizar una categoría de imagen")
public class ImageCategoryDictUpdateDto {

    @Schema(description = "Código único de la categoría", example = "PROFILE")
    @Size(min = 2, max = 50, message = "El código debe tener entre 2 y 50 caracteres")
    private String code;

    @Schema(description = "Nombre de la categoría", example = "Perfil")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Schema(description = "Descripción de la categoría", example = "Imágenes de perfil de usuarios")
    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String description;

    @Schema(description = "ID del estado", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID statusId;

    @Schema(description = "Indica si la categoría está activa", example = "true")
    private Boolean isActive;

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
}

