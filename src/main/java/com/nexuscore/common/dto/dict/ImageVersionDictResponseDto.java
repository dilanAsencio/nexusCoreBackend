package com.nexuscore.common.dto.dict;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for image version dictionary response.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información de una versión de imagen")
public class ImageVersionDictResponseDto {

    @Schema(description = "ID único de la versión", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Código único de la versión", example = "ORIGINAL")
    private String code;

    @Schema(description = "Nombre de la versión", example = "Original")
    private String name;

    @Schema(description = "Descripción de la versión", example = "Versión original sin procesamiento")
    private String description;

    @Schema(description = "Ancho en píxeles", example = "1920")
    private Integer width;

    @Schema(description = "Alto en píxeles", example = "1080")
    private Integer height;

    @Schema(description = "Calidad de compresión", example = "0.85")
    private BigDecimal quality;

    @Schema(description = "Formato de salida", example = "JPEG")
    private String format;

    @Schema(description = "Estado de la versión")
    private StatusInfo status;

    @Schema(description = "Indica si la versión está activa", example = "true")
    private Boolean isActive;

    @Schema(description = "Fecha de creación")
    private OffsetDateTime createdAt;

    @Schema(description = "Fecha de última actualización")
    private OffsetDateTime updatedAt;

    @Schema(description = "Fecha de eliminación (soft delete)")
    private OffsetDateTime deletedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del estado")
    public static class StatusInfo {
        @Schema(description = "ID del estado")
        private UUID id;

        @Schema(description = "Código del estado", example = "ACTIVE")
        private String code;

        @Schema(description = "Nombre del estado", example = "Activo")
        private String name;
    }
}

