package com.nexuscore.academic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for academic grade list responses
 * 
 * Contains essential fields for listing academic grades,
 * optimized for performance in list operations.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicGradeListDto {

    private UUID id;
    private UUID academicLevelId;
    private String name;
    private String code;
    private Integer gradeOrder;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private Integer availableCapacity;
    private String status;
    private Boolean enrollmentOpen;
    private Boolean isActive;
    private Boolean isFull;
    private LocalDateTime createdAt;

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
