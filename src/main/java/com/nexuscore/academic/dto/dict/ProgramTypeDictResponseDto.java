package com.nexuscore.academic.dto.dict;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for program type dictionary response.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información de un tipo de programa internacional")
public class ProgramTypeDictResponseDto {

    @Schema(description = "ID único del tipo de programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Código único del tipo de programa", example = "IB")
    private String code;

    @Schema(description = "Nombre del tipo de programa", example = "International Baccalaureate")
    private String name;

    @Schema(description = "Descripción del tipo de programa", example = "Programa del Bachillerato Internacional")
    private String description;

    @Schema(description = "Indica si el tipo de programa está activo", example = "true")
    private Boolean isActive;

    @Schema(description = "Fecha de creación")
    private OffsetDateTime createdAt;

    @Schema(description = "Fecha de última actualización")
    private OffsetDateTime updatedAt;

    @Schema(description = "Fecha de eliminación (soft delete)")
    private OffsetDateTime deletedAt;
}

