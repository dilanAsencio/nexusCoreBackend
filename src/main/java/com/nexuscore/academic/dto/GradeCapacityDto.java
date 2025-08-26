package com.nexuscore.academic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for grade capacity information
 * 
 * Contains capacity and availability information for academic grades.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeCapacityDto {

    private UUID gradeId;
    private String gradeName;
    private String gradeCode;
    private UUID academicLevelId;
    private String academicLevelName;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private Integer availableCapacity;
    private Double enrollmentPercentage;
    private Boolean enrollmentOpen;
    private Boolean isActive;

    /**
     * Gets the capacity status description
     * 
     * @return Human-readable capacity status
     */
    public String getCapacityStatus() {
        if (!isActive) {
            return "Inactive";
        }
        if (!enrollmentOpen) {
            return "Enrollment Closed";
        }
        if (availableCapacity <= 0) {
            return "Full Capacity";
        }
        if (availableCapacity <= 5) {
            return "Limited Availability";
        }
        return "Available";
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
        if (currentEnrollment >= maxCapacity) {
            return "Full";
        }
        if (enrollmentPercentage >= 0.9) {
            return "Nearly Full";
        }
        if (enrollmentPercentage >= 0.7) {
            return "High Enrollment";
        }
        if (enrollmentPercentage >= 0.5) {
            return "Moderate Enrollment";
        }
        return "Low Enrollment";
    }

    /**
     * Checks if the grade has available capacity
     * 
     * @return true if there's available capacity
     */
    public boolean hasAvailableCapacity() {
        return isActive && enrollmentOpen && availableCapacity > 0;
    }

    /**
     * Checks if the grade is at risk of overflow
     * 
     * @return true if enrollment is at 90% or higher
     */
    public boolean isAtRiskOfOverflow() {
        return enrollmentPercentage >= 0.9;
    }

    /**
     * Checks if the grade is underutilized
     * 
     * @return true if enrollment is below 30%
     */
    public boolean isUnderutilized() {
        return enrollmentPercentage < 0.3;
    }
}
