package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de respuesta con información detallada de un proceso de admisión para padres
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información detallada de un proceso de admisión")
public class AdmissionProcessDetailParentResponseDTO {

    @Schema(description = "ID único del proceso de admisión", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID admissionProcessId;

    @Schema(description = "Nombre del proceso de admisión", example = "Proceso de Admisión 2025")
    private String name;

    @Schema(description = "Descripción completa del proceso", example = "Descripción completa del proceso...")
    private String description;

    @Schema(description = "Año académico", example = "2025")
    private Integer academicYear;

    @Schema(description = "Fecha de inicio del proceso", example = "2024-11-01")
    private LocalDate startDate;

    @Schema(description = "Fecha de finalización del proceso", example = "2025-01-31")
    private LocalDate endDate;

    @Schema(description = "Lista de sedes disponibles para este proceso")
    private List<CampusInfoDTO> availableCampuses;

    @Schema(description = "Lista de grados disponibles para este proceso")
    private List<GradeInfoDTO> availableGrades;

    @Schema(description = "Documentos requeridos para el proceso")
    private List<RequiredDocumentDTO> requiredDocuments;

    @Schema(description = "Pasos del proceso de admisión")
    private List<String> processSteps;

    @Schema(description = "Indica si el proceso requiere entrevista", example = "true")
    private Boolean requiresInterview;

    @Schema(description = "Indica si el proceso requiere evaluación", example = "true")
    private Boolean requiresEvaluation;

    @Schema(description = "Indica si el padre ya aplicó a este proceso", example = "false")
    private Boolean hasApplied;

    /**
     * DTO para información básica de sede/campus
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información de sede/campus disponible")
    public static class CampusInfoDTO {
        
        @Schema(description = "ID de la sede", example = "123e4567-e89b-12d3-a456-426614174001")
        private UUID campusId;
        
        @Schema(description = "Nombre de la sede", example = "Campus Norte")
        private String name;
        
        @Schema(description = "Dirección de la sede", example = "Calle 100 #45-67")
        private String address;
        
        @Schema(description = "Ciudad de la sede", example = "Bogotá")
        private String city;
    }

    /**
     * DTO para información básica de grado académico
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información de grado académico disponible")
    public static class GradeInfoDTO {
        
        @Schema(description = "ID del grado", example = "123e4567-e89b-12d3-a456-426614174002")
        private UUID gradeId;
        
        @Schema(description = "Nombre del grado", example = "Primero")
        private String name;
        
        @Schema(description = "Nivel académico", example = "Primaria")
        private String level;
        
        @Schema(description = "Orden del grado", example = "1")
        private Integer order;
        
        @Schema(description = "Valor/costo del grado académico", example = "1500000.00")
        private BigDecimal value;
    }

    /**
     * DTO para documento requerido en el proceso de admisión
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Documento requerido para el proceso de admisión")
    public static class RequiredDocumentDTO {

        @Schema(description = "UUID del documento", example = "ec806b3e-11d1-435c-8a8c-ac68e822691b")
        private UUID documentTypeId;

        @Schema(description = "Nombre del documento", example = "Documento de identidad del aspirante")
        private String name;
        
        @Schema(description = "Descripción detallada del documento", example = "Registro civil o TI")
        private String description;
        
        @Schema(description = "Formatos permitidos", example = "[\"PDF\", \"JPG\", \"PNG\"]")
        private List<String> allowedFormats;
        
        @Schema(description = "Tamaño máximo permitido en MB", example = "5")
        private Integer maxSizeMB;
        
        @Schema(description = "Indica si el documento es obligatorio", example = "true")
        private Boolean isRequired;
    }
}

