package com.nexuscore.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO que representa un nivel académico con sus grados asociados.
 * 
 * Este DTO encapsula la estructura jerárquica de niveles y grados en el sistema académico,
 * proporcionando una representación completa de un nivel académico junto con todos los
 * grados que pertenecen a ese nivel. Es utilizado en diferentes contextos del módulo
 * académico tanto para consultas como para respuestas.
 * 
 * La estructura jerárquica permite una organización lógica:
 * Nivel Académico (ej: Preescolar) -> Grados Específicos (ej: Prejardín, Jardín)
 * 
 * Este DTO es multi-tenant aware y solo incluye niveles y grados activos en las consultas.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO que representa un nivel académico con sus grados asociados")
public class AcademicLevelWithGradesDto {

    @Schema(
        description = "ID único del nivel académico", 
        example = "880e8400-e29b-41d4-a716-446655440003",
        required = true
    )
    private UUID levelId;

    @Schema(
        description = "Nombre del nivel académico", 
        example = "Preescolar",
        required = true
    )
    private String levelName;

    @Schema(
        description = "Código único del nivel académico", 
        example = "PREESC",
        required = true
    )
    private String levelCode;

    @Schema(
        description = "Orden de visualización del nivel (menor número = mayor prioridad)", 
        example = "1",
        required = true
    )
    private Integer levelOrder;

    @Schema(
        description = "Descripción detallada del nivel académico", 
        example = "Educación inicial para niños de 3 a 5 años"
    )
    private String description;

    @Schema(
        description = "Indica si el nivel académico está activo", 
        example = "true",
        required = true
    )
    private Boolean isActive;

    @Schema(
        description = "Lista de grados asociados al nivel académico",
        required = true
    )
    @Builder.Default
    private List<AcademicGradeDto> grades = new ArrayList<>();

    /**
     * DTO interno que representa un grado académico específico.
     * 
     * Contiene toda la información detallada de un grado académico,
     * incluyendo rangos de edad, descripción y estado de activación.
     * Solo incluye grados activos (isActive = true) en las consultas.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Información detallada de un grado académico específico")
    public static class AcademicGradeDto {

        @Schema(
            description = "ID único del grado", 
            example = "990e8400-e29b-41d4-a716-446655440004",
            required = true
        )
        private UUID gradeId;

        @Schema(
            description = "Nombre del grado", 
            example = "Prejardín",
            required = true
        )
        private String gradeName;

        @Schema(
            description = "Código único del grado", 
            example = "PREJ",
            required = true
        )
        private String gradeCode;

        @Schema(
            description = "Orden de visualización del grado (menor número = mayor prioridad)", 
            example = "1",
            required = true
        )
        private Integer gradeOrder;

        @Schema(
            description = "Descripción detallada del grado", 
            example = "Primer año de educación preescolar"
        )
        private String description;

        @Schema(
            description = "Edad mínima requerida para el grado", 
            example = "3"
        )
        private Integer minimumAge;

        @Schema(
            description = "Edad máxima permitida para el grado", 
            example = "4"
        )
        private Integer maximumAge;

        @Schema(
            description = "Indica si el grado está activo", 
            example = "true",
            required = true
        )
        private Boolean isActive;
    }
}
