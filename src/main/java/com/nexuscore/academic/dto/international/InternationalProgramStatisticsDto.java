package com.nexuscore.academic.dto.international;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for international program statistics.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estadísticas de programas internacionales")
public class InternationalProgramStatisticsDto {

    @Schema(description = "Cantidad total de programas internacionales activos")
    private Long totalPrograms;

    @Schema(description = "Cantidad de campus con programas internacionales")
    private Long campusesWithPrograms;

    @Schema(description = "Cantidad de programas por tipo")
    private Map<String, Long> programsByType;

    @Schema(description = "Programas más ofrecidos")
    private List<ProgramTypeCountDto> mostOfferedPrograms;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Conteo de programas por tipo")
    public static class ProgramTypeCountDto {
        @Schema(description = "Código del tipo de programa", example = "IB")
        private String programTypeCode;

        @Schema(description = "Nombre del tipo de programa", example = "International Baccalaureate")
        private String programTypeName;

        @Schema(description = "Cantidad de programas de este tipo")
        private Long count;
    }
}

