package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.response.CampusGradesResponseDto;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.AcademicLevel;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.academic.repository.AcademicLevelRepository;
import com.nexuscore.academic.repository.AcademicGradeRepository;

import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.util.TenantContext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for admissions module operations.
 * <p>
 * Provides business logic for the admissions process, including:
 * </p>
 * <ul>
 *   <li>Querying available grades by campus</li>
 *   <li>Academic structure information for pre-registration</li>
 *   <li>Campus capacity and slot availability</li>
 * </ul>
 * <p>
 * All operations are tenant-aware and automatically filtered by the
 * authenticated user's tenant context. Access control is enforced
 * at the controller level via Spring Security.
 * </p>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdmissionsService {

    private final CampusRepository campusRepository;
    private final AcademicLevelRepository academicLevelRepository;
    private final AcademicGradeRepository academicGradeRepository;

    /**
     * Get available grades organized by academic levels for a specific campus.
     * <p>
     * This method retrieves all active academic levels and their associated
     * grades for a given campus within the user's tenant. Results are
     * organized hierarchically with levels sorted by levelOrder and grades
     * sorted by gradeOrder within each level.
     * </p>
     * <p>
     * Only returns active levels and grades. If configured, includes
     * information about available slots for each grade.
     * </p>
     *
     * @param campusId UUID of the campus to query
     * @return CampusGradesResponseDto with organized grade information
     * @throws ResourceNotFoundException if campus not found or doesn't belong to user's tenant
     * @throws IllegalArgumentException if campusId is null
     */
    public CampusGradesResponseDto getGradesByCampus(UUID campusId) {
        log.debug("Getting grades for campus: {}", campusId);

        if (campusId == null) {
            log.error("Campus ID is null");
            throw new IllegalArgumentException("Campus ID cannot be null");
        }

        UUID tenantId = TenantContext.getTenantId();
        log.debug("Current tenant ID: {}", tenantId);

        Campus campus = campusRepository.findByIdAndTenantId(campusId, tenantId)
            .orElseThrow(() -> {
                log.warn("Campus not found: {} for tenant: {}", campusId, tenantId);
                return ResourceNotFoundException.campus(campusId.toString());
            });

        log.info("Found campus: {} for tenant: {}", campus.getName(), tenantId);

        List<AcademicLevel> levels = academicLevelRepository
            .findByTenantIdAndIsActiveTrueOrderByLevelOrder(tenantId);

        log.debug("Found {} active levels for tenant", levels.size());

        List<CampusGradesResponseDto.LevelDto> levelDtos = levels.stream()
            .map(level -> mapLevelWithGrades(level, campusId, tenantId))
            .filter(levelDto -> !levelDto.getGrades().isEmpty())
            .toList();

        log.info("Mapped {} levels with grades for campus: {}", levelDtos.size(), campusId);

        return CampusGradesResponseDto.builder()
            .campusId(campusId)
            .campusName(campus.getName())
            .levels(levelDtos)
            .build();
    }

    /**
     * Map academic level with its grades to DTO.
     *
     * @param level Academic level entity
     * @param campusId Campus ID for filtering grades
     * @param tenantId Tenant ID for security
     * @return LevelDto with level and grade information
     */
    private CampusGradesResponseDto.LevelDto mapLevelWithGrades(
            AcademicLevel level, 
            UUID campusId, 
            UUID tenantId) {
        
        log.debug("Mapping level: {} (ID: {})", level.getName(), level.getId());
        
        List<AcademicGrade> grades = academicGradeRepository
            .findByAcademicLevelIdAndTenantIdAndIsActiveTrueOrderByGradeOrder(
                level.getId(), 
                tenantId
            );
        
        log.debug("Found {} active grades for level: {}", grades.size(), level.getName());
        
        List<CampusGradesResponseDto.GradeDto> gradeDtos = grades.stream()
            .map(this::mapGradeToDto)
            .toList();
        
        return CampusGradesResponseDto.LevelDto.builder()
            .levelId(level.getId())
            .levelName(level.getName())
            .levelOrder(level.getLevelOrder())
            .grades(gradeDtos)
            .build();
    }

    /**
     * Map academic grade entity to DTO.
     *
     * @param grade Academic grade entity
     * @return GradeDto with grade information
     */
    private CampusGradesResponseDto.GradeDto mapGradeToDto(AcademicGrade grade) {
        log.debug("Mapping grade: {} (ID: {})", grade.getName(), grade.getId());
        
        Integer availableSlots = calculateAvailableSlots(grade);
        
        return CampusGradesResponseDto.GradeDto.builder()
            .gradeId(grade.getId())
            .gradeName(grade.getName())
            .gradeOrder(grade.getGradeOrder())
            .availableSlots(availableSlots)
            .build();
    }

    /**
     * Calculate available slots for a grade.
     * <p>
     * If capacity is not configured, returns null.
     * Otherwise, calculates: maxCapacity - currentEnrollment
     * </p>
     *
     * @param grade Academic grade entity
     * @return Available slots or null if not configured
     */
    private Integer calculateAvailableSlots(AcademicGrade grade) {
        if (grade.getMaxCapacity() == null) {
            log.debug("No capacity configured for grade: {}", grade.getName());
            return null;
        }
        
        Integer enrolledStudents = grade.getCurrentEnrollment() != null 
            ? grade.getCurrentEnrollment() 
            : 0;
        
        Integer availableSlots = grade.getMaxCapacity() - enrolledStudents;
        
        log.debug("Grade: {}, Max Capacity: {}, Current Enrollment: {}, Available: {}", 
                 grade.getName(), grade.getMaxCapacity(), enrolledStudents, availableSlots);
        
        return Math.max(0, availableSlots);
    }

    public List<CampusGradesResponseDto.GradeDto> getGradesByBranchId(UUID campusBranchId) {
        UUID tenantId = TenantContext.getTenantId();

        List<AcademicLevel> levels = academicLevelRepository
                .findByCampusBranchIdAndTenantIdAndIsActiveTrueOrderByLevelOrder(campusBranchId, tenantId);

        if (levels.isEmpty()) {
            log.debug("No campus levels for campusBranch {} tenant: {}", campusBranchId, tenantId);
            return Collections.emptyList();
        }

        List<UUID> levelIds = levels.stream()
                .map(AcademicLevel::getId)
                .toList();

        List<AcademicGrade> grades = academicGradeRepository
                .findByAcademicLevelIdInAndTenantIdAndIsActiveTrueOrderByGradeOrder(levelIds, tenantId);

        if (grades.isEmpty()) {
            log.debug("No grades for levels {} tenant: {}", levelIds, tenantId);
            return Collections.emptyList();
        }

        return grades.stream()
                .map(grade -> CampusGradesResponseDto.GradeDto.builder()
                        .gradeId(grade.getId())
                        .gradeName(grade.getName())
                        .gradeOrder(grade.getGradeOrder())
                        .availableSlots(calculateAvailableSlots(grade))
                        .build())
                .toList();
    }
}
