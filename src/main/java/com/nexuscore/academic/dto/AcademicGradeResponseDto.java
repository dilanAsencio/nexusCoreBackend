package com.nexuscore.academic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for academic grade responses
 * 
 * Contains all the data returned when querying academic grades,
 * including computed fields for enrollment management.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicGradeResponseDto {

    private UUID id;
    private UUID tenantId;
    private UUID academicLevelId;
    private String name;
    private String description;
    private String code;
    private Integer gradeOrder;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private Integer availableCapacity;
    private Double enrollmentPercentage;
    private String status;
    private Boolean enrollmentOpen;
    private Boolean isActive;
    private Boolean isFull;
    private Boolean canEnroll;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID createdBy;
    private UUID updatedBy;

    /**
     * Gets the display name for the academic grade
     * 
     * @return Formatted display name
     */
    public String getDisplayName() {
        return String.format("%s (%s)", name, code);
    }

    /**
     * Gets the enrollment status description
     * 
     * @return Human-readable enrollment status
     */
    public String getEnrollmentStatus() {
        if (!enrollmentOpen) {
            return "Enrollment Closed";
        }
        if (isFull) {
            return "Full Capacity";
        }
        if (availableCapacity <= 5) {
            return "Limited Availability";
        }
        return "Available";
    }
}
