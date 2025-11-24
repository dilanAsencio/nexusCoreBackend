package com.nexuscore.academic.dto.international;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for international program public response.
 * Simplified version without sensitive information for public API.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta pública con información de un programa internacional")
public class InternationalProgramPublicDto {

    @Schema(description = "ID único del programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Código del tipo de programa", example = "IB")
    private String programTypeCode;

    @Schema(description = "Nombre del tipo de programa", example = "International Baccalaureate")
    private String programTypeName;

    @Schema(description = "Nombre del programa", example = "International Baccalaureate Diploma Programme")
    private String programName;

    @Schema(description = "Descripción del programa", example = "Programa de bachillerato internacional...")
    private String description;

    @Schema(description = "Código del nivel de certificación", example = "DP")
    private String certificationLevelCode;

    @Schema(description = "Nombre del nivel de certificación", example = "Diploma Programme")
    private String certificationLevelName;

    @Schema(description = "URL del logo del programa", example = "https://cdn.example.com/ib-logo.png")
    private String logoUrl;

    @Schema(description = "URL oficial del programa", example = "https://www.ibo.org")
    private String websiteUrl;

    @Schema(description = "Fecha de inicio del programa", example = "2020-01-15")
    private LocalDate startDate;
}

