package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.enums.AdmissionApplicationStatusCode;
import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admission.repository.AdmissionProcessRepository;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.repository.AcademicGradeRepository;
import com.nexuscore.academic.repository.CampusBranchRepository;
import com.nexuscore.admissions.parent.dto.CreateAdmissionApplicationRequestDTO;
import com.nexuscore.admissions.parent.dto.CreateAdmissionApplicationResponseDTO;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.Year;
import java.util.UUID;

/**
 * Service for managing parent admission applications
 * 
 * Handles the business logic for creating and managing admission applications
 * initiated by parents.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-15
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdmissionApplicationParentService {

    private final AdmissionApplicationRepository applicationRepository;
    private final AdmissionProcessRepository processRepository;
    private final CampusBranchRepository campusBranchRepository;
    private final AcademicGradeRepository gradeRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;

    /**
     * Creates a new admission application for a parent.
     * 
     * This method performs the following validations and operations:
     * 1. Validates that the admission process exists and is ACTIVE
     * 2. Validates that the campus and grade exist and belong to the tenant
     * 3. Validates that the parent hasn't already applied to this process
     * 4. Retrieves parent information from their profile
     * 5. Generates a unique application number
     * 6. Creates the application in DRAFT status
     * 
     * 
     * @param requestDTO   the request containing process, campus, and grade IDs
     * @param parentUserId the ID of the authenticated parent user
     * @param tenantId     the ID of the current tenant
     * @return CreateAdmissionApplicationResponseDTO with application details
     * @throws IllegalArgumentException if any ID is null
     * @throws RuntimeException         if process, campus, or grade not found
     * @throws IllegalStateException    if business rules are violated
     */
    @Transactional
    public CreateAdmissionApplicationResponseDTO createApplication(
            CreateAdmissionApplicationRequestDTO requestDTO,
            UUID parentUserId,
            UUID tenantId) {

        validateInputParameters(requestDTO, parentUserId, tenantId);

        AdmissionProcess process = validateAndGetProcess(
                requestDTO.getAdmissionProcessId(),
                tenantId);

        CampusBranch campusBranch = validateAndGetCampusBranch(
                requestDTO.getCampusId(),
                tenantId);

        AcademicGrade grade = validateAndGetGrade(
                requestDTO.getGradeId(),
                tenantId);

        validateNoDuplicateApplication(
                parentUserId,
                requestDTO.getAdmissionProcessId(),
                tenantId);

        UserEntity parentUser = getParentUserInformation(parentUserId, tenantId);

        StatusEntity draftStatus = getDraftStatus();

        String applicationNumber = generateApplicationNumber(tenantId);

        AdmissionApplication application = createApplicationEntity(
                requestDTO,
                parentUser,
                process,
                campusBranch,
                grade,
                draftStatus,
                applicationNumber,
                tenantId);

        AdmissionApplication savedApplication = applicationRepository.save(application);

        log.info("Successfully created admission application: id={}, number={}, parentUser={}, process={}",
                savedApplication.getId(),
                savedApplication.getApplicationNumber(),
                parentUserId,
                process.getId());

        return buildResponse(savedApplication, process, campusBranch, grade);
    }

    /**
     * Validates that all input parameters are not null.
     */
    private void validateInputParameters(
            CreateAdmissionApplicationRequestDTO requestDTO,
            UUID parentUserId,
            UUID tenantId) {

        if (requestDTO == null) {
            log.error("Request DTO cannot be null");
            throw new IllegalArgumentException("Request data cannot be null");
        }

        if (requestDTO.getAdmissionProcessId() == null) {
            log.error("Admission process ID cannot be null");
            throw new IllegalArgumentException("Admission process ID is required");
        }

        if (requestDTO.getCampusId() == null) {
            log.error("Campus ID cannot be null");
            throw new IllegalArgumentException("Campus ID is required");
        }

        if (requestDTO.getGradeId() == null) {
            log.error("Grade ID cannot be null");
            throw new IllegalArgumentException("Grade ID is required");
        }

        if (parentUserId == null) {
            log.error("Parent user ID cannot be null");
            throw new IllegalArgumentException("Parent user ID is required");
        }

        if (tenantId == null) {
            log.error("Tenant ID cannot be null");
            throw new IllegalArgumentException("Tenant ID is required");
        }
    }

    /**
     * Validates and retrieves the admission process.
     * Ensures the process exists, belongs to the tenant, and is ACTIVE.
     */
    private AdmissionProcess validateAndGetProcess(UUID processId, UUID tenantId) {
        AdmissionProcess process = processRepository
                .findByIdAndTenantId(processId, tenantId)
                .orElseThrow(() -> {
                    log.error("Admission process not found: processId={}, tenantId={}", processId, tenantId);
                    return new RuntimeException("Admission process not found");
                });

        if (process.getStatus() == null || !"ACTIVE".equals(process.getStatus().getCode())) {
            log.warn("Admission process is not active: processId={}, status={}",
                    processId, process.getStatus() != null ? process.getStatus().getCode() : "null");
            throw new IllegalStateException(
                    "This admission process is not currently accepting applications");
        }

        if (!Boolean.TRUE.equals(process.getIsActive())) {
            log.warn("Admission process is inactive: processId={}", processId);
            throw new IllegalStateException(
                    "This admission process is not currently accepting applications");
        }

        log.debug("Admission process validated: processId={}, name={}",
                process.getId(), process.getName());

        return process;
    }

    /**
     * Validates and retrieves the campus.
     */
    private CampusBranch validateAndGetCampusBranch(UUID campusBranchId, UUID tenantId) {
        CampusBranch campusBranch = campusBranchRepository
                .findById(campusBranchId)
                .orElseThrow(() -> {
                    log.error("Campus branch not found: campusBranchId={}", campusBranchId);
                    return new RuntimeException("Campus branch not found");
                });

        if (!campusBranch.isActive()) {
            log.warn("Campus branch is not active: campusBranchId={}", campusBranchId);
            throw new IllegalStateException("Selected campus branch is not currently available");
        }

        log.debug("Campus branch validated: campusBranchId={}, name={}", campusBranch.getId(), campusBranch.getName());

        return campusBranch;
    }

    /**
     * Validates and retrieves the grade.
     */
    private AcademicGrade validateAndGetGrade(UUID gradeId, UUID tenantId) {
        AcademicGrade grade = gradeRepository
                .findByIdAndTenantId(gradeId, tenantId)
                .orElseThrow(() -> {
                    log.error("Grade not found: gradeId={}, tenantId={}", gradeId, tenantId);
                    return new RuntimeException("Grade not found");
                });

        if (!Boolean.TRUE.equals(grade.getIsActive())) {
            log.warn("Grade is not active: gradeId={}", gradeId);
            throw new IllegalStateException("Selected grade is not currently available");
        }

        log.debug("Grade validated: gradeId={}, name={}", grade.getId(), grade.getName());

        return grade;
    }

    /**
     * Validates that the parent hasn't already applied to this process.
     */
    private void validateNoDuplicateApplication(
            UUID parentUserId,
            UUID processId,
            UUID tenantId) {

        StatusEntity cancelledStatus = statusRepository
                .findByCode(AdmissionApplicationStatusCode.CANCELLED.getCode())
                .orElseThrow(() -> new RuntimeException("CANCELLED status not found in system"));

        boolean hasExistingApplication = applicationRepository
                .existsByParentUserIdAndAdmissionProcessIdAndTenantIdAndStatusNot(
                        parentUserId,
                        processId,
                        tenantId,
                        cancelledStatus);

        if (hasExistingApplication) {
            log.warn("Parent has already applied to this process: parentUserId={}, processId={}",
                    parentUserId, processId);
            throw new IllegalStateException(
                    "You have already submitted an application for this admission process");
        }

        log.debug("No duplicate application found for parentUser={}, process={}",
                parentUserId, processId);
    }

    /**
     * Retrieves parent user information.
     */
    private UserEntity getParentUserInformation(UUID parentUserId, UUID tenantId) {
        UserEntity parentUser = userRepository
                .findByIdAndTenantId(parentUserId, tenantId)
                .orElseThrow(() -> {
                    log.error("Parent user not found: parentUserId={}, tenantId={}", parentUserId, tenantId);
                    return new RuntimeException("Parent user information not found");
                });

        log.debug("Parent user information retrieved: userId={}, email={}",
                parentUser.getId(), parentUser.getEmail());

        return parentUser;
    }

    /**
     * Gets the DRAFT status from the status table.
     */
    private StatusEntity getDraftStatus() {
        return statusRepository
                .findByCode(AdmissionApplicationStatusCode.DRAFT.getCode())
                .orElseThrow(() -> {
                    log.error("DRAFT status not found in system");
                    return new RuntimeException("System configuration error: DRAFT status not found");
                });
    }

    /**
     * Generates a unique application number.
     * Format: ADM-YYYY-NNN (e.g., ADM-2025-045)
     */
    private String generateApplicationNumber(UUID tenantId) {
        int currentYear = Year.now().getValue();

        long count = applicationRepository.countByTenantIdAndCreatedAtYear(tenantId, currentYear);

        String sequentialNumber = String.format("%03d", count + 1);

        String applicationNumber = String.format("ADM-%d-%s", currentYear, sequentialNumber);

        log.debug("Generated application number: {}", applicationNumber);

        return applicationNumber;
    }

    /**
     * Creates the AdmissionApplication entity.
     */
    private AdmissionApplication createApplicationEntity(
            CreateAdmissionApplicationRequestDTO requestDTO,
            UserEntity parentUser,
            AdmissionProcess process,
            CampusBranch campusBranch,
            AcademicGrade grade,
            StatusEntity draftStatus,
            String applicationNumber,
            UUID tenantId) {

        AdmissionApplication application = new AdmissionApplication();

        // ==================== INFORMACIÓN DEL PROCESO Y CONFIGURACIÓN ====================
        
        application.setId(UUID.randomUUID());
        application.setTenantId(tenantId);
        application.setApplicationNumber(applicationNumber);
        application.setAdmissionProcess(process);
        application.setCampusBranch(campusBranch);
        application.setAcademicGrade(grade);
        application.setParentUser(parentUser);
        application.setStatus(draftStatus);

        // Año académico solicitado (del DTO, no del proceso)
        application.setAcademicYear(requestDTO.getYearRequested());
        log.debug("Academic year set from request: {}", requestDTO.getYearRequested());

        // ==================== DATOS BÁSICOS DEL ESTUDIANTE (desde DTO) ====================
        
        // Nombres del aspirante (trim para eliminar espacios extra)
        application.setAspirantFirstName(requestDTO.getAspirantFirstName().trim());
        application.setAspirantLastName(requestDTO.getAspirantLastName().trim());
        log.debug("Aspirant name set: {} {}", 
                requestDTO.getAspirantFirstName(), 
                requestDTO.getAspirantLastName());
        
        // Fecha de nacimiento
        application.setAspirantDateOfBirth(requestDTO.getAspirantDateOfBirth());
        
        // Calcular edad del aspirante (para logging y validaciones)
        int aspirantAge = Period.between(
                requestDTO.getAspirantDateOfBirth(), 
                LocalDate.now()
        ).getYears();
        log.debug("Aspirant age calculated: {} years old", aspirantAge);

        // ==================== DATOS DEL PADRE (pre-llenados desde UserEntity) ====================
        
        application.setParentFirstName(parentUser.getFirstName() != null ? parentUser.getFirstName() : "");
        application.setParentLastName(parentUser.getLastName() != null ? parentUser.getLastName() : "");
        application.setParentEmail(parentUser.getEmail());

        // ==================== CAMPOS QUE SE COMPLETARÁN DESPUÉS ====================
        
        // Estos campos se llenarán cuando el padre complete el formulario completo (PUT request):
        // - aspirantDocumentType, aspirantDocumentNumber, aspirantGender
        // - parentRelationship, parentDocumentType, parentDocumentNumber, parentPhone, parentAddress
        // - emergencyContact (name, relationship, phone)
        // - specialConditions, howDidYouKnow
        // - acceptedTerms, acceptedDataProcessing
        
        application.setAspirantDocumentNumber("");
        application.setParentRelationship("");
        application.setParentDocumentNumber("");
        application.setParentPhone("");

        // ==================== ESTADO Y COMPLETITUD ====================
        
        // Porcentaje de completitud inicial: ~25%
        // Con los datos capturados (nombres, fecha nacimiento, proceso, campus, grado)
        // tenemos aproximadamente 6-7 campos de ~25-30 campos totales requeridos
        application.setCompletionPercentage(25);
        log.debug("Initial completion percentage set: 25%");

        // ==================== AUDITORÍA Y CONTROL ====================
        
        OffsetDateTime now = OffsetDateTime.now();
        application.setCreatedAt(now);
        application.setUpdatedAt(now);
        application.setCreatedBy(parentUser);
        application.setUpdatedBy(parentUser);

        // Comentarios iniciales (opcional)
        if (requestDTO.getComments() != null && !requestDTO.getComments().isEmpty()) {
            application.setObservations(requestDTO.getComments().trim());
            log.debug("Initial comments added: {}", requestDTO.getComments());
        }

        application.setIsActive(true);

        log.debug("Application entity created successfully: number={}, status={}, aspirant={} {}",
                applicationNumber, 
                draftStatus.getCode(),
                application.getAspirantFirstName(),
                application.getAspirantLastName());

        return application;
    }

    /**
     * Builds the response DTO with application details.
     */
    private CreateAdmissionApplicationResponseDTO buildResponse(
            AdmissionApplication application,
            AdmissionProcess process,
            CampusBranch campusBranch,
            AcademicGrade grade) {

        // Calcular edad del aspirante (para logging)
        int aspirantAge = Period.between(
                application.getAspirantDateOfBirth(),
                LocalDate.now()
        ).getYears();

        // Construir nombre completo del aspirante (para logging)
        String aspirantFullName = application.getAspirantFirstName() + " " + 
                                application.getAspirantLastName();

        log.debug("Building response for aspirant: {} (age: {}), year: {}", 
                aspirantFullName, aspirantAge, application.getAcademicYear());

        return CreateAdmissionApplicationResponseDTO.builder()
                .applicationId(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .status(application.getStatus().getCode())
                .processName(process.getName())
                .campusName(campusBranch.getName())
                .gradeName(grade.getName())
                .createdAt(application.getCreatedAt().toLocalDateTime())
                .message("Solicitud iniciada exitosamente. Por favor complete el formulario.")
                .nextStepUrl("/admission-applications/" + application.getId() + "/edit")
                .build();
    }
}
