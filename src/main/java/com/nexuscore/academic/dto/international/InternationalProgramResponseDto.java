package com.nexuscore.academic.dto.international;

import com.nexuscore.academic.dto.dict.CertificationLevelDictResponseDto;
import com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for international program response (admin API).
 * Includes complete information including audit fields and related dictionaries.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información completa de un programa internacional")
public class InternationalProgramResponseDto {

    @Schema(description = "ID único del programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "ID del tenant", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID tenantId;

    @Schema(description = "ID del campus que ofrece el programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID campusId;

    @Schema(description = "ID del tipo de programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID programTypeId;

    @Schema(description = "Información del tipo de programa")
    private ProgramTypeDictResponseDto programType;

    @Schema(description = "Nombre del programa", example = "International Baccalaureate Diploma Programme")
    private String programName;

    @Schema(description = "Descripción detallada del programa", example = "Programa de bachillerato internacional...")
    private String description;

    @Schema(description = "ID del nivel de certificación", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID certificationLevelId;

    @Schema(description = "Información del nivel de certificación")
    private CertificationLevelDictResponseDto certificationLevel;

    @Schema(description = "Número de acreditación oficial", example = "IB-001234")
    private String accreditationNumber;

    @Schema(description = "Fecha de inicio del programa", example = "2020-01-15")
    private LocalDate startDate;

    @Schema(description = "Indica si el programa es visible en el landing público", example = "true")
    private Boolean isVisiblePublic;

    @Schema(description = "Orden de visualización", example = "1")
    private Integer displayOrder;

    @Schema(description = "URL del logo del programa", example = "https://cdn.example.com/ib-logo.png")
    private String logoUrl;

    @Schema(description = "URL oficial del programa", example = "https://www.ibo.org")
    private String websiteUrl;

    @Schema(description = "Indica si el programa está activo", example = "true")
    private Boolean isActive;

    @Schema(description = "Fecha de creación")
    private LocalDateTime createdAt;

    @Schema(description = "Fecha de última actualización")
    private LocalDateTime updatedAt;

    @Schema(description = "Fecha de eliminación (soft delete)")
    private LocalDateTime deletedAt;

    @Schema(description = "ID del usuario que creó el programa")
    private UUID createdBy;

    @Schema(description = "ID del usuario que actualizó el programa")
    private UUID updatedBy;

    @Schema(description = "ID del usuario que eliminó el programa")
    private UUID deletedBy;
}

