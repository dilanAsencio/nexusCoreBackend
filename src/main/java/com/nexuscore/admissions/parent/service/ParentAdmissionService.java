package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import com.nexuscore.admission.model.AdmissionProcessCampus;
import com.nexuscore.admission.model.AdmissionProcessDocument;
import com.nexuscore.admission.model.AdmissionProcessGrade;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admission.repository.AdmissionProcessCampusRepository;
import com.nexuscore.admission.repository.AdmissionProcessDocumentRepository;
import com.nexuscore.admission.repository.AdmissionProcessGradeRepository;
import com.nexuscore.admission.repository.AdmissionProcessRepository;
import com.nexuscore.admissions.parent.dto.AdmissionProcessDetailParentResponseDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessDetailParentResponseDTO.RequiredDocumentDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO.AvailableProcessDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO.CampusInfoDTO;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.repository.AcademicLevelRepository;
import com.nexuscore.academic.repository.CampusBranchRepository;
import com.nexuscore.academic.repository.CampusRepository;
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
    private final AdmissionProcessDocumentRepository admissionProcessDocumentRepository;
    private final CampusRepository campusRepository;
    private final CampusBranchRepository campusBranchRepository;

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
     * Gets admission processes filtered by a specific campus.
     * 
     * @param campusId ID of the campus to filter by
     * @param tenantId ID of the tenant
     * @param parentId ID of the authenticated parent
     * @return DTO with processes for the specific campus
     */
    public AdmissionProcessParentResponseDTO getProcessesByCampus(
            UUID campusId, UUID tenantId, UUID parentId) {
        
        log.info("Getting admission processes for campus={}, tenant={}, parent={}", 
                campusId, tenantId, parentId);
        
        // Verificar que el campus existe y pertenece al tenant
        boolean campusExists = campusRepository.existsByIdAndTenantIdAndIsActiveTrue(
                campusId, tenantId);
        
        if (!campusExists) {
            throw new RuntimeException("Campus not found or not accessible for tenant");
        }
        
        // Obtener procesos activos filtrados por campus
        List<AdmissionProcess> processes = admissionProcessRepository
                .findActiveProcessesByCampus(campusId, tenantId);
        
        log.info("Found {} active processes for campus={}", processes.size(), campusId);
        
        // Mapear a DTOs
        LocalDate now = LocalDate.now();
        List<AvailableProcessDTO> processDTOs = processes.stream()
                .map(process -> buildAvailableProcessDTO(process, now, tenantId, parentId))
                .collect(Collectors.toList());
        
        return AdmissionProcessParentResponseDTO.builder()
                .availableProcesses(processDTOs)
                .build();
    }

    /**
     * Gets detailed information about a specific admission process.
     * 
     * Retrieves complete details including required documents, process steps,
     * available campuses and grades, and whether the parent has already applied.
     * 
     * 
     * @param admissionProcessId UUID of the admission process
     * @param tenantId UUID of the tenant
     * @param parentId UUID of the parent user
     * @return AdmissionProcessDetailParentResponseDTO with complete process details
     * @throws IllegalArgumentException if any parameter is null
     * @throws RuntimeException if process not found
     */
    public AdmissionProcessDetailParentResponseDTO getProcessDetail(
            UUID admissionProcessId, 
            UUID tenantId, 
            UUID parentId) {
        
        log.info("Getting admission process detail: processId={}, parent={}, tenant={}", 
                admissionProcessId, parentId, tenantId);

        if (admissionProcessId == null) {
            log.error("AdmissionProcessId cannot be null");
            throw new IllegalArgumentException("AdmissionProcessId cannot be null");
        }
        if (tenantId == null) {
            log.error("TenantId cannot be null");
            throw new IllegalArgumentException("TenantId cannot be null");
        }
        if (parentId == null) {
            log.error("ParentId cannot be null");
            throw new IllegalArgumentException("ParentId cannot be null");
        }

        try {
            AdmissionProcess process = admissionProcessRepository
                .findByIdAndTenantId(admissionProcessId, tenantId)
                .orElseThrow(() -> {
                    log.warn("Admission process not found: processId={}, tenantId={}", 
                            admissionProcessId, tenantId);
                    return new RuntimeException("Proceso de admisión no encontrado");
                });

            log.debug("Found admission process: {}", process.getName());

            List<AdmissionProcessDetailParentResponseDTO.CampusInfoDTO> availableCampuses = 
                getDetailedCampuses(admissionProcessId, tenantId);
            log.debug("Found {} campuses for process detail", availableCampuses.size());

            List<AdmissionProcessDetailParentResponseDTO.GradeInfoDTO> availableGrades = 
                getDetailedGrades(admissionProcessId, tenantId);
            log.debug("Found {} grades for process detail", availableGrades.size());

            List<RequiredDocumentDTO> requiredDocuments = 
                getRequiredDocuments(admissionProcessId);
            log.debug("Found {} required documents", requiredDocuments.size());

            List<String> processSteps = getProcessSteps(process);
            log.debug("Process has {} steps", processSteps.size());

            Optional<AdmissionApplication> existingApplication = admissionApplicationRepository
                .findLatestNonCancelledByTenantAndProcessAndParent(
                    tenantId, 
                    admissionProcessId, 
                    parentId, 
                    "CANCELLED"
                );
            
            boolean hasApplied = existingApplication.isPresent();
            UUID applicationId = existingApplication.map(AdmissionApplication::getId).orElse(null);
            log.debug("Parent {} hasApplied={} for process {} (applicationId={})", 
                    parentId, hasApplied, admissionProcessId, applicationId);

            AdmissionProcessDetailParentResponseDTO response = AdmissionProcessDetailParentResponseDTO.builder()
                .admissionProcessId(process.getId())
                .name(process.getName())
                .description(process.getDescription())
                .academicYear(process.getAcademicYear())
                .startDate(process.getStartDate())
                .endDate(process.getEndDate())
                .availableCampuses(availableCampuses)
                .availableGrades(availableGrades)
                .requiredDocuments(requiredDocuments)
                .processSteps(processSteps)
                .requiresInterview(process.getRequiresInterview())
                .requiresEvaluation(process.getRequiresEvaluation())
                .hasApplied(hasApplied)
                .build();

            log.info("Successfully built process detail for processId={}, parent={}", 
                    admissionProcessId, parentId);

            return response;

        } catch (RuntimeException e) {
            log.error("Error getting process detail: processId={}, error={}", 
                    admissionProcessId, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error getting process detail: processId={}, error={}", 
                    admissionProcessId, e.getMessage(), e);
            throw new RuntimeException("Error al obtener el detalle del proceso de admisión", e);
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

        List<AdmissionProcessParentResponseDTO.CampusInfoDTO> availableCampuses = getAvailableCampuses(process.getId(), tenantId);
        log.debug("Found {} campuses for process {}", availableCampuses.size(), process.getId());

        List<AdmissionProcessParentResponseDTO.GradeInfoDTO> availableGrades = getAvailableGrades(process.getId(), tenantId);
        log.debug("Found {} grades for process {}", availableGrades.size(), process.getId());

        Optional<AdmissionApplication> existingApplication = admissionApplicationRepository
            .findLatestNonCancelledByTenantAndProcessAndParent(
                tenantId, 
                process.getId(), 
                parentId, 
                "CANCELLED"
            );

        boolean hasApplied = existingApplication.isPresent();
        UUID myApplicationId = existingApplication.map(AdmissionApplication::getId).orElse(null);

        log.debug("Parent {} hasApplied={} for process {} (applicationId={})", 
                parentId, hasApplied, process.getId(), myApplicationId);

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
     * Gets available campus branches (sedes) for an admission process.
     * 
     * Retrieves branches from the academic grades associated with the process.
     * Each grade belongs to an academic level, which belongs to a campus branch.
     * 
     * @param admissionProcessId UUID of the admission process
     * @param tenantId UUID of the tenant
     * @return List of CampusInfoDTO with branch information
     */
    private List<AdmissionProcessParentResponseDTO.CampusInfoDTO> getAvailableCampuses(
            UUID admissionProcessId, UUID tenantId) {
        
        List<AdmissionProcessGrade> processGrades = admissionProcessGradeRepository
            .findByAdmissionProcessIdWithGrade(admissionProcessId);

        Set<UUID> academicLevelIds = processGrades.stream()
            .map(pg -> pg.getAcademicGrade().getAcademicLevelId())
            .collect(Collectors.toSet());

        Map<UUID, UUID> levelToBranchMap = new HashMap<>();
        for (UUID levelId : academicLevelIds) {
            academicLevelRepository.findByIdAndTenantId(levelId, tenantId)
                .ifPresent(level -> levelToBranchMap.put(levelId, level.getCampusBranchId()));
        }

        Set<UUID> campusBranchIds = new HashSet<>(levelToBranchMap.values());

        List<CampusBranch> campusBranches = campusBranchRepository.findAllById(campusBranchIds);

        return campusBranches.stream()
            .filter(CampusBranch::isActive)
            .map(branch -> AdmissionProcessParentResponseDTO.CampusInfoDTO.builder()
                .campusId(branch.getId())
                .name(branch.getName())
                .address(branch.getFullAddress())
                .build())
            .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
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
    private List<AdmissionProcessParentResponseDTO.GradeInfoDTO> getAvailableGrades(
            UUID admissionProcessId, UUID tenantId) {
        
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

                return AdmissionProcessParentResponseDTO.GradeInfoDTO.builder()
                    .gradeId(grade.getId())
                    .name(grade.getName())
                    .academicLevel(academicLevelName)
                    .value(grade.getValor())
                    .build();
            })
            .collect(Collectors.toList());
    }

    /**
     * Gets detailed campus branch information for process detail view.
     * 
     * Includes complete address information from campus branches.
     * 
     * @param admissionProcessId UUID of the admission process
     * @param tenantId UUID of the tenant
     * @return List of detailed CampusInfoDTO
     */
    private List<AdmissionProcessDetailParentResponseDTO.CampusInfoDTO> getDetailedCampuses(
            UUID admissionProcessId, UUID tenantId) {
        
        // Get all grades associated with the process
        List<AdmissionProcessGrade> processGrades = admissionProcessGradeRepository
            .findByAdmissionProcessIdWithGrade(admissionProcessId);

        // Get academic level IDs from the grades
        Set<UUID> academicLevelIds = processGrades.stream()
            .map(pg -> pg.getAcademicGrade().getAcademicLevelId())
            .collect(Collectors.toSet());

        // Get academic levels to obtain campus branch IDs
        Map<UUID, UUID> levelToBranchMap = new HashMap<>();
        for (UUID levelId : academicLevelIds) {
            academicLevelRepository.findByIdAndTenantId(levelId, tenantId)
                .ifPresent(level -> levelToBranchMap.put(levelId, level.getCampusBranchId()));
        }

        Set<UUID> campusBranchIds = new HashSet<>(levelToBranchMap.values());

        List<CampusBranch> campusBranches = campusBranchRepository.findAllById(campusBranchIds);

        return campusBranches.stream()
            .filter(CampusBranch::isActive)
            .map(branch -> AdmissionProcessDetailParentResponseDTO.CampusInfoDTO.builder()
                .campusId(branch.getId())
                .name(branch.getName())
                .address(branch.getFullAddress())
                .city(branch.getCity())
                .build())
            .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
            .collect(Collectors.toList());
    }

    /**
     * Gets detailed grade information for process detail view.
     * 
     * Includes academic level and grade order.
     * 
     * @param admissionProcessId UUID of the admission process
     * @param tenantId UUID of the tenant
     * @return List of detailed GradeInfoDTO
     */
    private List<AdmissionProcessDetailParentResponseDTO.GradeInfoDTO> getDetailedGrades(
            UUID admissionProcessId, UUID tenantId) {
        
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
                String levelName = academicLevelNames.getOrDefault(
                    grade.getAcademicLevelId(),
                    "Nivel no especificado"
                );

                return AdmissionProcessDetailParentResponseDTO.GradeInfoDTO.builder()
                    .gradeId(grade.getId())
                    .name(grade.getName())
                    .level(levelName)
                    .order(grade.getGradeOrder())
                    .value(grade.getValor())
                    .build();
            })
            .collect(Collectors.toList());
    }

    /**
     * Gets required documents for an admission process.
     * 
     * @param admissionProcessId UUID of the admission process
     * @return List of RequiredDocumentDTO
     */
    private List<RequiredDocumentDTO> getRequiredDocuments(UUID admissionProcessId) {
        List<AdmissionProcessDocument> documents = admissionProcessDocumentRepository
            .findByAdmissionProcess_Id(admissionProcessId);

        return documents.stream()
            .map(doc -> {
                RequiredDocumentDTO dto = RequiredDocumentDTO.builder()
                    .documentTypeId(doc.getDocumentType().getId())
                    .name(doc.getName())
                    .description(doc.getDescription())
                    .allowedFormats(doc.getAllowedFormats() != null ? doc.getAllowedFormats() : List.of("PDF", "JPG", "PNG"))
                    .maxSizeMB(doc.getMaxSizeMb())
                    .isRequired(doc.getIsRequired())
                    .build();
                return dto;
            })
            .collect(Collectors.toList());
    }

    /**
     * Gets process steps from admission process configuration.
     * 
     * Returns a predefined list of steps. This could be customized
     * in the future to retrieve from database configuration.
     * 
     * @param process Admission process entity
     * @return List of process step descriptions
     */
    private List<String> getProcessSteps(AdmissionProcess process) {
        List<String> steps = new ArrayList<>();
        
        steps.add("1. Completar formulario de admisión");
        steps.add("2. Subir documentos requeridos");
        steps.add("3. Esperar revisión del equipo de admisiones");
        
        if (Boolean.TRUE.equals(process.getRequiresInterview())) {
            steps.add("4. Entrevista con el equipo académico");
        }
        
        if (Boolean.TRUE.equals(process.getRequiresEvaluation())) {
            int stepNumber = Boolean.TRUE.equals(process.getRequiresInterview()) ? 5 : 4;
            steps.add(stepNumber + ". Evaluación académica");
        }
        
        int finalStep = steps.size() + 1;
        steps.add(finalStep + ". Resultado final de admisión");
        
        return steps;
    }
}

