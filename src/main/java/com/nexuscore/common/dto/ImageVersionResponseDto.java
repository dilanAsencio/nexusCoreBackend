package com.nexuscore.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for image version response.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información de una versión de imagen")
public class ImageVersionResponseDto {

    @Schema(description = "ID de la versión de imagen", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Información de la versión del diccionario")
    private VersionInfo version;

    @Schema(description = "URL pública del archivo", example = "/files/images/PROFILE/USER/123e4567/original.jpg")
    private String fileUrl;

    @Schema(description = "Ruta física del archivo", example = "/app/uploads/images/PROFILE/USER/123e4567/original.jpg")
    private String filePath;

    @Schema(description = "Ancho en píxeles", example = "1920")
    private Integer width;

    @Schema(description = "Alto en píxeles", example = "1080")
    private Integer height;

    @Schema(description = "Tamaño del archivo en bytes", example = "123456")
    private Long fileSize;

    @Schema(description = "Tipo MIME", example = "image/jpeg")
    private String mimeType;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información de la versión del diccionario")
    public static class VersionInfo {
        @Schema(description = "ID de la versión")
        private UUID id;

        @Schema(description = "Código de la versión", example = "ORIGINAL")
        private String code;

        @Schema(description = "Nombre de la versión", example = "Original")
        private String name;
    }
}

