package com.nexuscore.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Academic Grade entity for NexusCore Academic platform
 * 
 * Represents specific grades within an academic level (e.g., 1°, 2°, 3° within Primaria)
 * Each grade belongs to an academic level and has capacity and enrollment management.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "academic_grade",
       indexes = {
           @Index(name = "idx_academic_grade_tenant_level_code", 
                  columnList = "tenant_id, academic_level_id, code", unique = true),
           @Index(name = "idx_academic_grade_tenant", columnList = "tenant_id"),
           @Index(name = "idx_academic_grade_level", columnList = "academic_level_id"),
           @Index(name = "idx_academic_grade_active", columnList = "is_active"),
           @Index(name = "idx_academic_grade_status", columnList = "status"),
           @Index(name = "idx_academic_grade_enrollment", columnList = "enrollment_open")
       })
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicGrade {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(name = "tenant_id", nullable = false, columnDefinition = "uuid")
    private UUID tenantId;

    @Column(name = "academic_level_id", nullable = false, columnDefinition = "uuid")
    private UUID academicLevelId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "grade_order", nullable = false)
    private Integer gradeOrder;

    @Column(name = "max_capacity", nullable = false)
    @Builder.Default
    private Integer maxCapacity = 30;

    @Column(name = "current_enrollment", nullable = false)
    @Builder.Default
    private Integer currentEnrollment = 0;

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "active";

    @Column(name = "enrollment_open", nullable = false)
    @Builder.Default
    private Boolean enrollmentOpen = true;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", columnDefinition = "uuid")
    private UUID createdBy;

    @Column(name = "updated_by", columnDefinition = "uuid")
    private UUID updatedBy;

    /**
     * Validates that the academic grade has required fields
     * 
     * @return true if the grade is valid
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               code != null && !code.trim().isEmpty() &&
               gradeOrder != null && gradeOrder > 0 &&
               maxCapacity != null && maxCapacity > 0 &&
               currentEnrollment != null && currentEnrollment >= 0 &&
               tenantId != null && academicLevelId != null;
    }

    /**
     * Gets a display name for the academic grade
     * 
     * @return Formatted display name
     */
    public String getDisplayName() {
        return String.format("%s (%s)", name, code);
    }

    /**
     * Checks if the grade has available capacity for enrollment
     * 
     * @return true if there's available capacity
     */
    public boolean hasAvailableCapacity() {
        return currentEnrollment < maxCapacity;
    }

    /**
     * Gets the available capacity for enrollment
     * 
     * @return Number of available spots
     */
    public Integer getAvailableCapacity() {
        return Math.max(0, maxCapacity - currentEnrollment);
    }

    /**
     * Gets the enrollment percentage
     * 
     * @return Enrollment percentage as a decimal (0.0 to 1.0)
     */
    public Double getEnrollmentPercentage() {
        if (maxCapacity == 0) {
            return 0.0;
        }
        return (double) currentEnrollment / maxCapacity;
    }

    /**
     * Checks if the grade is at full capacity
     * 
     * @return true if the grade is full
     */
    public boolean isFull() {
        return currentEnrollment >= maxCapacity;
    }

    /**
     * Checks if enrollment is possible (open and has capacity)
     * 
     * @return true if enrollment is possible
     */
    public boolean canEnroll() {
        return enrollmentOpen && hasAvailableCapacity() && isActive;
    }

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
        if (getAvailableCapacity() <= 0) {
            return "Full Capacity";
        }
        if (getAvailableCapacity() <= 5) {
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
        if (getEnrollmentPercentage() >= 0.9) {
            return "Nearly Full";
        }
        if (getEnrollmentPercentage() >= 0.7) {
            return "High Enrollment";
        }
        if (getEnrollmentPercentage() >= 0.5) {
            return "Moderate Enrollment";
        }
        return "Low Enrollment";
    }
}
