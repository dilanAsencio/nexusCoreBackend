package com.nexuscore.academic.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for academic level statistics.
 * Contains aggregated data about academic levels in the system.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AcademicLevelStatisticsDto {

    /**
     * Total number of academic levels
     */
    private Long totalAcademicLevels;

    /**
     * Number of active academic levels
     */
    private Long activeAcademicLevels;

    /**
     * Number of inactive academic levels
     */
    private Long inactiveAcademicLevels;

    /**
     * Average number of grades per academic level
     */
    private Double averageGradesPerLevel;

    /**
     * Academic levels grouped by status
     */
    private Map<String, Long> levelsByStatus;

    /**
     * Academic levels grouped by age range
     */
    private Map<String, Long> levelsByAgeRange;

    /**
     * Top academic levels by number of grades
     */
    private List<AcademicLevelGradeCountDto> topLevelsByGrades;

    /**
     * Academic levels with no grades assigned
     */
    private List<String> levelsWithNoGrades;

    /**
     * Distribution of grade orders
     */
    private Map<Integer, Long> gradeOrderDistribution;

    /**
     * Recent activity (last 30 days)
     */
    private RecentActivityDto recentActivity;

    /**
     * DTO for academic level with grade count
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AcademicLevelGradeCountDto {
        private String academicLevelId;
        private String academicLevelName;
        private String academicLevelCode;
        private Long gradeCount;
        private Integer gradeOrder;
    }

    /**
     * DTO for recent activity statistics
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivityDto {
        private Long levelsCreatedLast30Days;
        private Long levelsUpdatedLast30Days;
        private Long levelsDeactivatedLast30Days;
        private List<String> recentlyModifiedLevels;
    }
}
