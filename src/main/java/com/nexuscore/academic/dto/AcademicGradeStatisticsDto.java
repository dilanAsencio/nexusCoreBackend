package com.nexuscore.academic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for academic grade statistics
 * 
 * Contains comprehensive statistics about academic grades including
 * capacity, enrollment, and performance metrics.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicGradeStatisticsDto {

    private Long totalAcademicGrades;
    private Long activeAcademicGrades;
    private Long inactiveAcademicGrades;
    private Long gradesWithEnrollmentOpen;
    private Long gradesWithEnrollmentClosed;

    private Long totalCapacity;
    private Long totalEnrollment;
    private Long totalAvailableCapacity;
    private Double averageEnrollmentPercentage;
    private Long fullGrades;
    private Long gradesWithAvailableCapacity;

    private Map<String, Long> gradesByAcademicLevel;
    private Map<String, Long> enrollmentByAcademicLevel;
    private Map<String, Double> averageEnrollmentByLevel;

    private Map<String, Long> gradesByStatus;
    private Map<String, Long> enrollmentByStatus;

    private Map<Integer, Long> gradesByCapacity;
    private Map<String, Long> enrollmentByCapacityRange;

    private List<AcademicGradeEnrollmentDto> topGradesByEnrollment;
    private List<AcademicGradeEnrollmentDto> gradesWithHighestCapacity;

    private RecentActivityDto recentActivity;

    private PerformanceMetricsDto performanceMetrics;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AcademicGradeEnrollmentDto {
        private String gradeId;
        private String gradeName;
        private String gradeCode;
        private String academicLevelName;
        private Integer maxCapacity;
        private Integer currentEnrollment;
        private Integer availableCapacity;
        private Double enrollmentPercentage;
        private String enrollmentStatus;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentActivityDto {
        private Long gradesCreatedLast30Days;
        private Long gradesUpdatedLast30Days;
        private Long gradesDeactivatedLast30Days;
        private List<AcademicGradeEnrollmentDto> recentlyModifiedGrades;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PerformanceMetricsDto {
        private Double averageCapacityUtilization;
        private Double enrollmentGrowthRate;
        private Long gradesAtRiskOfOverflow;
        private Long gradesUnderutilized;
        private Map<String, Double> enrollmentTrends;
    }
}
