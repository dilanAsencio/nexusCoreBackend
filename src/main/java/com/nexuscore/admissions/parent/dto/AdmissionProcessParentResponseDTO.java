package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de respuesta para procesos de admisión disponibles para padres
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Procesos de admisión disponibles para padres")
public class AdmissionProcessParentResponseDTO {

    @Schema(description = "Lista de procesos de admisión disponibles", required = true)
    @NotNull
    private List<AvailableProcessDTO> availableProcesses;

    /**
     * DTO interno para información de un proceso de admisión disponible
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información de un proceso de admisión disponible")
    public static class AvailableProcessDTO {

        @Schema(description = "ID único del proceso de admisión", example = "123e4567-e89b-12d3-a456-426614174000")
        @NotNull
        private UUID admissionProcessId;

        @Schema(description = "Nombre del proceso de admisión", example = "Admisiones 2025")
        @NotNull
        private String name;

        @Schema(description = "Descripción del proceso de admisión", example = "Proceso de admisión para el año académico 2025")
        private String description;

        @Schema(description = "Año académico", example = "2025")
        @NotNull
        private Integer academicYear;

        @Schema(description = "Fecha de inicio del proceso", example = "2025-01-01")
        @NotNull
        private LocalDate startDate;

        @Schema(description = "Fecha de finalización del proceso", example = "2025-03-31")
        @NotNull
        private LocalDate endDate;

        @Schema(description = "Días restantes para el cierre del proceso", example = "45")
        private Long daysRemaining;

        @Schema(description = "Lista de campus disponibles para este proceso")
        private List<CampusBranchInfoDTO> availableCampuses;

        @Schema(description = "Lista de grados disponibles para este proceso")
        private List<GradeInfoDTO> availableGrades;

        @Schema(description = "Indica si el proceso requiere entrevista", example = "true")
        @NotNull
        private Boolean requiresInterview;

        @Schema(description = "Indica si el proceso requiere evaluación", example = "true")
        @NotNull
        private Boolean requiresEvaluation;

        @Schema(description = "Indica si el padre ya ha aplicado a este proceso", example = "false")
        @NotNull
        private Boolean hasApplied;

        @Schema(description = "ID de la aplicación existente del padre (si ya aplicó)", example = "123e4567-e89b-12d3-a456-426614174001")
        private UUID myApplicationId;
    }

    /**
     * DTO interno para información de un campus
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información básica de un campus")
    public static class CampusBranchInfoDTO {

        @Schema(description = "ID único del campus", example = "123e4567-e89b-12d3-a456-426614174002")
        @NotNull
        private UUID campusBranchId;

        @Schema(description = "Nombre del campus", example = "Campus Principal")
        @NotNull
        private String name;
        
        @Schema(description = "Dirección completa del campus", example = "Calle 123 #45-67, Bogotá")
        private String address;
    }

    /**
     * DTO interno para información de un grado académico
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información básica de un grado académico")
    public static class GradeInfoDTO {

        @Schema(description = "ID único del grado", example = "123e4567-e89b-12d3-a456-426614174003")
        @NotNull
        private UUID gradeId;

        @Schema(description = "Nombre del grado", example = "1° Primaria")
        @NotNull
        private String name;

        @Schema(description = "Nivel académico", example = "Primaria")
        @NotNull
        private String academicLevel;
        
        @Schema(description = "Valor/costo del grado académico", example = "1500000.00")
        private BigDecimal value;
    }
}

