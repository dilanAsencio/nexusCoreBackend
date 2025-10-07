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
 * DTO de respuesta para grados organizados por niveles académicos para un campus específico.
 * 
 * Este DTO se utiliza en el endpoint de admisiones que retorna los grados disponibles
 * organizados por niveles académicos para un campus específico. Es utilizado por el
 * sistema de admisiones autenticado con JWT para mostrar las opciones de inscripción
 * disponibles para los estudiantes.
 * 
 * La estructura jerárquica permite una navegación intuitiva:
 * Campus -> Niveles Académicos -> Grados Específicos
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta con grados organizados por niveles académicos para un campus específico")
public class CampusGradesResponseDto {

    @Schema(
        description = "ID único del campus o sede", 
        example = "770e8400-e29b-41d4-a716-446655440002",
        required = true
    )
    private UUID campusId;

    @Schema(
        description = "Nombre del campus o sede", 
        example = "Sede Norte",
        required = true
    )
    private String campusName;

    @Schema(
        description = "Lista de niveles académicos con sus grados disponibles",
        required = true
    )
    @Builder.Default
    private List<LevelDto> levels = new ArrayList<>();

    /**
     * DTO interno que representa un nivel académico con sus grados asociados.
     * 
     * Contiene la información de un nivel académico específico (como Preescolar,
     * Primaria, Secundaria) junto con todos los grados disponibles en ese nivel.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Información de un nivel académico con sus grados asociados")
    public static class LevelDto {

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
            description = "Orden de visualización del nivel (menor número = mayor prioridad)", 
            example = "1",
            required = true
        )
        private Integer levelOrder;

        @Schema(
            description = "Lista de grados disponibles dentro de este nivel",
            required = true
        )
        @Builder.Default
        private List<GradeDto> grades = new ArrayList<>();
    }

    /**
     * DTO interno que representa un grado específico con información de cupos disponibles.
     * 
     * Contiene la información detallada de un grado académico específico,
     * incluyendo la cantidad de cupos disponibles para inscripciones.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Información de un grado específico con cupos disponibles")
    public static class GradeDto {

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
            description = "Orden de visualización del grado (menor número = mayor prioridad)", 
            example = "1",
            required = true
        )
        private Integer gradeOrder;

        @Schema(
            description = "Número de cupos disponibles para inscripción en este grado", 
            example = "30"
        )
        private Integer availableSlots;
    }
}
