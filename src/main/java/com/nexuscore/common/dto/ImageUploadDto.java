package com.nexuscore.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for uploading a single image.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para subir una imagen")
public class ImageUploadDto {

    @Schema(description = "ID de la categoría de imagen", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "La categoría es obligatoria")
    private UUID categoryId;

    @Schema(description = "ID del tipo de entidad a la que pertenece la imagen", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "El tipo de entidad es obligatorio")
    private UUID entityTypeId;

    @Schema(description = "ID de la entidad a la que pertenece la imagen", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "El ID de la entidad es obligatorio")
    private UUID entityId;
}

