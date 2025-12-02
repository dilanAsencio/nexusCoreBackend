package com.nexuscore.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for image response.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información de una imagen")
public class ImageResponseDto {

    @Schema(description = "ID de la imagen", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Información de la categoría")
    private CategoryInfo category;

    @Schema(description = "Información del tipo de entidad")
    private EntityTypeInfo entityType;

    @Schema(description = "ID de la entidad", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID entityId;

    @Schema(description = "Nombre original del archivo", example = "profile.jpg")
    private String originalFilename;

    @Schema(description = "Tipo MIME", example = "image/jpeg")
    private String mimeType;

    @Schema(description = "Tamaño del archivo en bytes", example = "123456")
    private Long fileSize;

    @Schema(description = "Información del estado")
    private StatusInfo status;

    @Schema(description = "Lista de versiones de la imagen")
    private List<ImageVersionResponseDto> versions;

    @Schema(description = "Indica si la imagen está activa", example = "true")
    private Boolean isActive;

    @Schema(description = "Fecha de subida")
    private OffsetDateTime uploadedAt;

    @Schema(description = "Información del usuario que subió la imagen")
    private UserInfo uploadedBy;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información de la categoría")
    public static class CategoryInfo {
        @Schema(description = "ID de la categoría")
        private UUID id;

        @Schema(description = "Código de la categoría", example = "PROFILE")
        private String code;

        @Schema(description = "Nombre de la categoría", example = "Perfil")
        private String name;
    }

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

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del tipo de entidad")
    public static class EntityTypeInfo {
        @Schema(description = "ID del tipo de entidad")
        private UUID id;

        @Schema(description = "Código del tipo de entidad", example = "USER")
        private String code;

        @Schema(description = "Nombre del tipo de entidad", example = "Usuario")
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del usuario")
    public static class UserInfo {
        @Schema(description = "ID del usuario")
        private UUID id;

        @Schema(description = "Nombre de usuario", example = "admin")
        private String username;

        @Schema(description = "Email del usuario", example = "admin@example.com")
        private String email;
    }
}

