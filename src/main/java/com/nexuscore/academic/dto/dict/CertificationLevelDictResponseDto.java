package com.nexuscore.academic.dto.dict;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for certification level dictionary response.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información de un nivel de certificación")
public class CertificationLevelDictResponseDto {

    @Schema(description = "ID único del nivel de certificación", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Código único del nivel de certificación", example = "DP")
    private String code;

    @Schema(description = "Nombre del nivel de certificación", example = "Diploma Programme")
    private String name;

    @Schema(description = "Descripción del nivel de certificación", example = "Programa del Diploma (16-19 años)")
    private String description;

    @Schema(description = "ID del tipo de programa al que pertenece", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID programTypeId;

    @Schema(description = "Información del tipo de programa")
    private ProgramTypeDictResponseDto programType;

    @Schema(description = "Indica si el nivel de certificación está activo", example = "true")
    private Boolean isActive;

    @Schema(description = "Fecha de creación")
    private OffsetDateTime createdAt;

    @Schema(description = "Fecha de última actualización")
    private OffsetDateTime updatedAt;

    @Schema(description = "Fecha de eliminación (soft delete)")
    private OffsetDateTime deletedAt;
}

