package com.nexuscore.admissions.parent.service;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admissions.parent.dto.ParentApplicationListResponseDTO;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for listing admission applications from parent perspective.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ParentApplicationListService {

    private final AdmissionApplicationRepository admissionApplicationRepository;

    /**
     * Lists all admission applications for the authenticated parent user.
     * Filters by tenant and parent user, ordered by creation date descending.
     *
     * @param parentUserId UUID of the authenticated parent user
     * @return List of application DTOs with summary information
     */
    @Transactional(readOnly = true)
    public List<ParentApplicationListResponseDTO> listMyApplications(UUID parentUserId) {
        UUID tenantId = TenantContext.getTenantId();
        
        log.info("Listing applications for parent: {} in tenant: {}", parentUserId, tenantId);
        
        List<AdmissionApplication> applications = admissionApplicationRepository
            .findAllByParentUserIdAndTenantId(parentUserId, tenantId);
        
        log.info("Found {} applications for parent: {}", applications.size(), parentUserId);
        
        return applications.stream()
            .map(this::mapToListDTO)
            .collect(Collectors.toList());
    }

    /**
     * Maps an AdmissionApplication entity to a list response DTO.
     * Calculates lastActivity as the most recent timestamp.
     *
     * @param application the application entity
     * @return mapped DTO
     */
    private ParentApplicationListResponseDTO mapToListDTO(AdmissionApplication application) {
        OffsetDateTime lastActivityOffset = application.getUpdatedAt();
        if (application.getSubmittedAt() != null && application.getSubmittedAt().isAfter(lastActivityOffset)) {
            lastActivityOffset = application.getSubmittedAt();
        }
        
        String aspirantName = application.getAspirantFirstName() + " " + 
                             application.getAspirantLastName();
        
        String statusLabel = application.getStatus() != null ? 
                            application.getStatus().getName() : "Desconocido";
        
        String statusCode = application.getStatus() != null ?
                           application.getStatus().getCode() : "UNKNOWN";
        
        return ParentApplicationListResponseDTO.builder()
            .admissionProcessId(application.getAdmissionProcess().getId())
            .applicationId(application.getId())
            .applicationNumber(application.getApplicationNumber())
            .status(statusCode)
            .statusLabel(statusLabel)
            .processName(application.getAdmissionProcess().getName())
            .aspirantName(aspirantName)
            .campusName(application.getCampusBranch().getName())
            .gradeName(application.getAcademicGrade().getName())
            .academicYear(application.getAcademicYear())
            .completionPercentage(application.getCompletionPercentage())
            .createdAt(application.getCreatedAt() != null ? application.getCreatedAt().toLocalDateTime() : null)
            .submittedAt(application.getSubmittedAt() != null ? application.getSubmittedAt().toLocalDateTime() : null)
            .lastActivity(lastActivityOffset != null ? lastActivityOffset.toLocalDateTime() : null)
            .build();
    }
}
