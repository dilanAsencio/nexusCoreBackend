package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import com.nexuscore.admission.model.AdmissionProcessCampus;
import com.nexuscore.admission.model.AdmissionProcessGrade;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admission.repository.AdmissionProcessCampusRepository;
import com.nexuscore.admission.repository.AdmissionProcessGradeRepository;
import com.nexuscore.admission.repository.AdmissionProcessRepository;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO.AvailableProcessDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO.CampusInfoDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO.GradeInfoDTO;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.repository.AcademicLevelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for parent admission operations
 * 
 * Provides business logic for parents to view and interact with admission processes.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-14
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ParentAdmissionService {

    private final AdmissionProcessRepository admissionProcessRepository;
    private final AdmissionApplicationRepository admissionApplicationRepository;
    private final AdmissionProcessCampusRepository admissionProcessCampusRepository;
    private final AdmissionProcessGradeRepository admissionProcessGradeRepository;
    private final AcademicLevelRepository academicLevelRepository;

    /**
     * Gets all available admission processes for a parent user.
     * 
     * Retrieves active admission processes within the current date range,
     * includes information about available campuses and grades,
     * and checks if the parent has already applied to each process.
     * 
     * @param tenantId UUID of the tenant
     * @param parentId UUID of the parent user
     * @return AdmissionProcessParentResponseDTO with list of available processes
     * @throws IllegalArgumentException if tenantId or parentId is null
     */
    public AdmissionProcessParentResponseDTO getAvailableProcesses(UUID tenantId, UUID parentId) {
        log.info("Getting available admission processes for parent={}, tenant={}", parentId, tenantId);

        if (tenantId == null) {
            log.error("TenantId cannot be null");
            throw new IllegalArgumentException("TenantId cannot be null");
        }
        if (parentId == null) {
            log.error("ParentId cannot be null");
            throw new IllegalArgumentException("ParentId cannot be null");
        }

        LocalDate now = LocalDate.now();
        log.debug("Current date: {}", now);

        try {
            List<AdmissionProcess> activeProcesses = admissionProcessRepository
                .findActiveProcessesByTenantAndDate(tenantId, now);

            log.debug("Found {} active processes", activeProcesses.size());

            List<AvailableProcessDTO> availableProcessDTOs = activeProcesses.stream()
                .map(process -> buildAvailableProcessDTO(process, now, tenantId, parentId))
                .collect(Collectors.toList());

            log.info("Found {} available processes for parent={}", availableProcessDTOs.size(), parentId);

            return AdmissionProcessParentResponseDTO.builder()
                .availableProcesses(availableProcessDTOs)
                .build();

        } catch (Exception e) {
            log.error("Error getting available processes for parent={}: {}", parentId, e.getMessage(), e);
            throw new RuntimeException("Error al obtener los procesos de admisión disponibles", e);
        }
    }

    /**
     * Builds an AvailableProcessDTO from an AdmissionProcess entity.
     * 
     * @param process Admission process entity
     * @param currentDate Current date for calculating days remaining
     * @param tenantId Tenant ID
     * @param parentId Parent user ID
     * @return AvailableProcessDTO with complete process information
     */
    private AvailableProcessDTO buildAvailableProcessDTO(
        AdmissionProcess process,
        LocalDate currentDate,
        UUID tenantId,
        UUID parentId
    ) {
        log.debug("Building DTO for process: {} (ID: {})", process.getName(), process.getId());

        Long daysRemaining = ChronoUnit.DAYS.between(currentDate, process.getEndDate());
        log.debug("Days remaining for process {}: {}", process.getId(), daysRemaining);

        List<CampusInfoDTO> availableCampuses = getAvailableCampuses(process.getId());
        log.debug("Found {} campuses for process {}", availableCampuses.size(), process.getId());

        List<GradeInfoDTO> availableGrades = getAvailableGrades(process.getId(), tenantId);
        log.debug("Found {} grades for process {}", availableGrades.size(), process.getId());

        Optional<AdmissionApplication> existingApplication = admissionApplicationRepository
            .findByTenantIdAndAdmissionProcess_IdAndParentUser_Id(tenantId, process.getId(), parentId);

        boolean hasApplied = existingApplication.isPresent();
        UUID myApplicationId = existingApplication.map(AdmissionApplication::getId).orElse(null);

        log.debug("Parent {} hasApplied={} for process {}", parentId, hasApplied, process.getId());

        return AvailableProcessDTO.builder()
            .admissionProcessId(process.getId())
            .name(process.getName())
            .description(process.getDescription())
            .academicYear(process.getAcademicYear())
            .startDate(process.getStartDate())
            .endDate(process.getEndDate())
            .daysRemaining(daysRemaining)
            .availableCampuses(availableCampuses)
            .availableGrades(availableGrades)
            .requiresInterview(process.getRequiresInterview())
            .requiresEvaluation(process.getRequiresEvaluation())
            .hasApplied(hasApplied)
            .myApplicationId(myApplicationId)
            .build();
    }

    /**
     * Gets available campuses for an admission process.
     * 
     * @param admissionProcessId UUID of the admission process
     * @return List of CampusInfoDTO
     */
    private List<CampusInfoDTO> getAvailableCampuses(UUID admissionProcessId) {
        List<AdmissionProcessCampus> processCampuses = admissionProcessCampusRepository
            .findByAdmissionProcessIdWithCampus(admissionProcessId);

        return processCampuses.stream()
            .map(pc -> {
                Campus campus = pc.getCampus();
                return CampusInfoDTO.builder()
                    .campusId(campus.getId())
                    .name(campus.getName())
                    .build();
            })
            .collect(Collectors.toList());
    }

    /**
     * Gets available grades for an admission process.
     * 
     * Includes the academic level name for each grade.
     * 
     * @param admissionProcessId UUID of the admission process
     * @param tenantId UUID of the tenant
     * @return List of GradeInfoDTO
     */
    private List<GradeInfoDTO> getAvailableGrades(UUID admissionProcessId, UUID tenantId) {
        List<AdmissionProcessGrade> processGrades = admissionProcessGradeRepository
            .findByAdmissionProcessIdWithGrade(admissionProcessId);

        Set<UUID> academicLevelIds = processGrades.stream()
            .map(pg -> pg.getAcademicGrade().getAcademicLevelId())
            .collect(Collectors.toSet());

        Map<UUID, String> academicLevelNames = new HashMap<>();
        for (UUID levelId : academicLevelIds) {
            academicLevelRepository.findByIdAndTenantId(levelId, tenantId)
                .ifPresent(level -> academicLevelNames.put(levelId, level.getName()));
        }

        return processGrades.stream()
            .map(pg -> {
                AcademicGrade grade = pg.getAcademicGrade();
                String academicLevelName = academicLevelNames.getOrDefault(
                    grade.getAcademicLevelId(),
                    "Nivel no especificado"
                );

                return GradeInfoDTO.builder()
                    .gradeId(grade.getId())
                    .name(grade.getName())
                    .academicLevel(academicLevelName)
                    .build();
            })
            .collect(Collectors.toList());
    }
}

