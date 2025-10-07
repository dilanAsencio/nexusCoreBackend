package com.nexuscore.academic.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO that represents an academic grade with available slots information for admissions.
 * 
 * This DTO is specifically designed for admission processes where it's necessary to know
 * the availability of slots per grade. It provides comprehensive information about a
 * grade including its capacity details, enrollment status, and contextual information
 * about the academic level it belongs to.
 * 
 * The availableSlots field is calculated as: totalCapacity - enrolledStudents
 * This DTO is multi-tenant aware and only returns active grades (isActive = true).
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO that represents an academic grade with available slots information for admissions")
public class GradeWithSlotsDto {

    @Schema(
        description = "Unique identifier of the academic grade", 
        example = "990e8400-e29b-41d4-a716-446655440004",
        required = true
    )
    private UUID gradeId;

    @Schema(
        description = "Name of the academic grade", 
        example = "Prejardín",
        required = true
    )
    private String gradeName;

    @Schema(
        description = "Unique code of the academic grade", 
        example = "PREJ",
        required = true
    )
    private String gradeCode;

    @Schema(
        description = "Display order of the grade (lower number = higher priority)", 
        example = "1",
        required = true
    )
    private Integer gradeOrder;

    @Schema(
        description = "ID of the academic level this grade belongs to", 
        example = "880e8400-e29b-41d4-a716-446655440003",
        required = true
    )
    private UUID levelId;

    @Schema(
        description = "Name of the academic level this grade belongs to", 
        example = "Preescolar",
        required = true
    )
    private String levelName;

    @Schema(
        description = "Number of available slots for admission in this grade", 
        example = "15"
    )
    private Integer availableSlots;

    @Schema(
        description = "Total capacity of the grade", 
        example = "30"
    )
    private Integer totalCapacity;

    @Schema(
        description = "Current number of enrolled students in this grade", 
        example = "15",
        required = true
    )
    private Integer enrolledStudents;

    @Schema(
        description = "Indicates if the grade is currently active", 
        example = "true",
        required = true
    )
    private Boolean isActive;
}
