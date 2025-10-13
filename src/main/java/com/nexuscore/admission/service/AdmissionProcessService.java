package com.nexuscore.admission.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.repository.AcademicGradeRepository;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.model.*;
import com.nexuscore.admission.repository.*;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.InvalidOperationException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdmissionProcessService {

    private final AdmissionProcessRepository admissionProcessRepository;
    private final AdmissionProcessCampusRepository processCampusRepository;
    private final AdmissionProcessGradeRepository processGradeRepository;
    private final AdmissionProcessDocumentRepository processDocumentRepository;
    private final CampusRepository campusRepository;
    private final AcademicGradeRepository gradeRepository;
    private final StatusRepository statusRepository;
    private final UserRepository  userRepository;
    private final AdmissionApplicationRepository admissionApplicationRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public AdmissionProcessResponseDTO createAdmissionProcess(AdmissionProcessRequestDTO request) {

        UUID userId = SecurityUtils.getCurrentUserId();
        UUID tenantId = TenantContext.getTenantId();

        LocalDate startDate = LocalDate.parse(request.getStartDate());
        LocalDate endDate = LocalDate.parse(request.getEndDate());
        if (!endDate.isAfter(startDate)) {
            throw new InvalidOperationException("La fecha de finalización debe ser posterior a la de inicio.");
        }

        List<UUID> campusIds = request.getCampuses().stream()
                .map(UUID::fromString)
                .collect(Collectors.toList());
        List<Campus> campuses = campusRepository.findAllById(campusIds);
        if (campuses.size() != campusIds.size()) {
            throw new ResourceNotFoundException("Uno o más campus no existen en el sistema.", ErrorCode.CAMPUS_002);
        }

        List<UUID> gradeIds = request.getGrades().stream()
                .map(UUID::fromString)
                .collect(Collectors.toList());
        List<AcademicGrade> grades = gradeRepository.findAllById(gradeIds);
        if (grades.size() != gradeIds.size()) {
            throw new ResourceNotFoundException("Uno o más grados académicos no existen en el sistema.", ErrorCode.GRADE_002);
        }

        StatusEntity draft = statusRepository.findByCode(StatusConstants.DRAFT)
                .orElseThrow(() -> new ResourceNotFoundException("Status not found", ErrorCode.NOT_FOUND));

        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));

        AdmissionProcess process = AdmissionProcess.builder()
                .name(request.getName())
                .description(request.getDescription())
                .academicYear(request.getAcademicYear())
                .startDate(startDate)
                .endDate(endDate)
                .status(draft)
                .requiresInterview(request.isRequiresInterview())
                .requiresEvaluation(request.isRequiresEvaluation())
                .maxApplications(request.getMaxApplications())
                .notificationSettings(request.getNotificationSettings() != null
                        ? objectMapper.convertValue(request.getNotificationSettings(), Map.class)
                        : null)
                .tenantId(tenantId)
                .createdBy(user)
                .createdAt(OffsetDateTime.now())
                .build();

        admissionProcessRepository.save(process);

        campuses.forEach(campus -> {
            AdmissionProcessCampus admissionProcessCampus = AdmissionProcessCampus.builder()
                    .admissionProcess(process)
                    .campus(campus)
                    .build();
            processCampusRepository.save(admissionProcessCampus);
        });

        grades.forEach(grade -> {
            AdmissionProcessGrade admissionProcessGrade = AdmissionProcessGrade.builder()
                    .admissionProcess(process)
                    .academicGrade(grade)
                    .build();
            processGradeRepository.save(admissionProcessGrade);
        });

        if (request.getRequiredDocuments() != null) {
            request.getRequiredDocuments().forEach(doc -> {
                DocumentType documentType = documentTypeRepository.findById(UUID.fromString(doc.getDocumentType())).orElseThrow(() -> new ResourceNotFoundException("DocumentType not found", ErrorCode.NOT_FOUND));
                AdmissionProcessDocument document = AdmissionProcessDocument.builder()
                        .admissionProcess(process)
                        .documentType(documentType)
                        .name(doc.getName())
                        .description(doc.getDescription())
                        .isRequired(doc.isRequired())
                        .allowedFormats(doc.getAllowedFormats())
                        .maxSizeMb(doc.getMaxSizeMB())
                        .displayOrder(0)
                        .createdAt(OffsetDateTime.now())
                        .build();
                processDocumentRepository.save(document);
            });
        }

        return AdmissionProcessResponseDTO.builder()
                .admissionProcessId(process.getId())
                .name(process.getName())
                .status(process.getStatus().getName())
                .academicYear(process.getAcademicYear())
                .startDate(process.getStartDate().toString())
                .endDate(process.getEndDate().toString())
                .createdAt(process.getCreatedAt())
                .createdBy(user.getId())
                .build();
    }

    public PagedResponseDTO<AdmissionProcessListResponseDTO> listAdmissionProcesses(
            String status,
            Integer academicYear,
            OffsetDateTime createdAfter,
            int page,
            int size) {

        UUID tenantId = TenantContext.getTenantId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Object[]> results = admissionProcessRepository.findAllWithStats(
                tenantId,
                status,
                academicYear,
                createdAfter != null ? createdAfter.toString() : null,
                pageable
        );

        List<AdmissionProcessListResponseDTO> content = results.getContent().stream()
                .map(r -> AdmissionProcessListResponseDTO.builder()
                        .admissionProcessId(((UUID) r[0]))
                        .name((String) r[1])
                        .status((String) r[2])
                        .academicYear(r[3] != null ? ((Number) r[3]).intValue() : null)
                        .startDate(r[4] != null ? ((java.sql.Date) r[4]) : null)
                        .endDate(r[5] != null ? ((java.sql.Date) r[5]) : null)
                        .createdAt(r[6] != null ? ((java.time.Instant) r[6]).atOffset(OffsetDateTime.now().getOffset()) : null)
                        .applicationsCount(((Number) r[7]).longValue())
                        .pending(((Number) r[8]).longValue())
                        .underReview(((Number) r[9]).longValue())
                        .approved(((Number) r[10]).longValue())
                        .rejected(((Number) r[11]).longValue())
                        .inProgress(((Number) r[12]).longValue())
                        .build())
                .collect(Collectors.toList());

        return PagedResponseDTO.<AdmissionProcessListResponseDTO>builder()
                .content(content)
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .currentPage(results.getNumber())
                .build();
    }

    public AdmissionProcessDetailResponseDTO GetAdmissionProcessDetail(UUID admissionProcessId) {

        UUID tenantId = TenantContext.getTenantId();
        Map<String, Object> row = admissionProcessRepository.findAdmissionProcessDetail(tenantId, admissionProcessId);

        System.out.println("--------------------------------------");
        System.out.println("--------------------------------------");
        System.out.println("row: " + row);
        System.out.println("--------------------------------------");
        System.out.println("--------------------------------------");
        if (row == null || row.isEmpty()) {
            throw new NoSuchElementException("El proceso de admisión no existe o no pertenece al tenant actual");
        }

        AdmissionProcessDetailResponseDTO dto = mapRowToDto(row);
        return dto;
    }

    private AdmissionProcessDetailResponseDTO mapRowToDto(Map<String, Object> row) {
        try {
            return AdmissionProcessDetailResponseDTO.builder()
                    .admissionProcessId((UUID) row.get("admission_process_id"))
                    .name((String) row.get("name"))
                    .description((String) row.get("description"))
                    .status((String) row.get("status"))
                    .academicYear(row.get("academic_year") != null ? ((Number) row.get("academic_year")).intValue() : null)
                    .startDate(row.get("start_date") != null ? row.get("start_date").toString() : null)
                    .endDate(row.get("end_date") != null ? row.get("end_date").toString() : null)
                    .requiresInterview(Boolean.TRUE.equals(row.get("requires_interview")))
                    .requiresEvaluation(Boolean.TRUE.equals(row.get("requires_evaluation")))
                    .maxApplications(row.get("max_applications") != null ? ((Number) row.get("max_applications")).intValue() : 0)
                    .createdAt(row.get("created_at") != null ? ((java.time.Instant) row.get("created_at")).atOffset(OffsetDateTime.now().getOffset()) : null)
                    .updatedAt(row.get("updated_at") != null ? ((java.time.Instant) row.get("updated_at")).atOffset(OffsetDateTime.now().getOffset()) : null)
                    .campuses(parseJsonList(row.get("campuses")))
                    .grades(parseJsonList(row.get("grades")))
                    .requiredDocuments(parseJsonList(row.get("required_documents")))
                    .statistics(parseJsonMap(row.get("statistics")))
                    .build();
        } catch (Exception e) {
            System.out.println("Exception mapRowToDto: " + e.getMessage());
            throw new RuntimeException("Error mapping admission process detail: " + e.getMessage());
        }
    }

    private List<Map<String, Object>> parseJsonList(Object value) {
        if (value == null) return Collections.emptyList();
        try {
            String json = value.toString();
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            System.out.println("Exception parseJsonList: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private Map<String, Object> parseJsonMap(Object value) {
        if (value == null) return Collections.emptyMap();
        try {
            String json = value.toString();
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            System.out.println("Exception parseJsonMap: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Transactional
    public AdmissionProcessResponseDTO updateAdmissionProcess(UUID admissionProcessId, AdmissionProcessRequestDTO dto) {
        try {
            UUID userId = SecurityUtils.getCurrentUserId();
            UUID tenantId = TenantContext.getTenantId();

            AdmissionProcess process = admissionProcessRepository.findByIdAndTenantId(admissionProcessId, tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Proceso de admisión no encontrado", ErrorCode.NOT_FOUND));

            if (StatusConstants.CLOSED.equals(process.getStatus().getCode())) {
                throw new InvalidOperationException("No se puede actualizar un proceso cerrado.");
            }

            boolean hasApplications = admissionApplicationRepository.existsByAdmissionProcessId(admissionProcessId);
            if (hasApplications && !Objects.equals(process.getAcademicYear(), dto.getAcademicYear())) {
                throw new InvalidOperationException("No se puede cambiar el año académico si ya hay solicitudes.");
            }

            LocalDate startDate = LocalDate.parse(dto.getStartDate());
            LocalDate endDate = LocalDate.parse(dto.getEndDate());
            if (!endDate.isAfter(startDate)) {
                throw new InvalidOperationException("La fecha de finalización debe ser posterior a la de inicio.");
            }

            process.setName(dto.getName());
            process.setDescription(dto.getDescription());
            process.setAcademicYear(dto.getAcademicYear());
            process.setStartDate(startDate);
            process.setEndDate(endDate);
            process.setRequiresInterview(dto.isRequiresInterview());
            process.setRequiresEvaluation(dto.isRequiresEvaluation());
            process.setMaxApplications(dto.getMaxApplications());
            process.setNotificationSettings(dto.getNotificationSettings() != null
                    ? objectMapper.convertValue(dto.getNotificationSettings(), Map.class)
                    : null);
            process.setUpdatedBy(userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado", ErrorCode.NOT_FOUND)));
            process.setUpdatedAt(OffsetDateTime.now());

            admissionProcessRepository.save(process);

            // Actualizar Campuses
            if (dto.getCampuses() != null) {
                processCampusRepository.deleteAllByAdmissionProcessId(admissionProcessId);
                processCampusRepository.flush();
                Set<Campus> campuses = campusRepository.findAllById(
                        dto.getCampuses().stream().map(UUID::fromString).collect(Collectors.toSet())
                ).stream().collect(Collectors.toSet());
                campuses.forEach(c -> processCampusRepository.save(AdmissionProcessCampus.builder()
                        .admissionProcess(process)
                        .campus(c)
                        .build()));
            }

            // Actualizar Grades
            if (dto.getGrades() != null) {
                processGradeRepository.deleteAllByAdmissionProcessId(admissionProcessId);
                processGradeRepository.flush();
                Set<AcademicGrade> grades = gradeRepository.findAllById(
                        dto.getGrades().stream().map(UUID::fromString).collect(Collectors.toSet())
                ).stream().collect(Collectors.toSet());
                grades.forEach(g -> processGradeRepository.save(AdmissionProcessGrade.builder()
                        .admissionProcess(process)
                        .academicGrade(g)
                        .build()));
            }

            // Actualizar Required Documents
            if (dto.getRequiredDocuments() != null) {
                processDocumentRepository.deleteAllByAdmissionProcessId(admissionProcessId);
                processDocumentRepository.flush();
                dto.getRequiredDocuments().forEach(doc -> {
                    DocumentType documentType = documentTypeRepository.findById(UUID.fromString(doc.getDocumentType()))
                            .orElseThrow(() -> new ResourceNotFoundException("DocumentType no encontrado: " + doc.getDocumentType(), ErrorCode.NOT_FOUND));
                    processDocumentRepository.save(AdmissionProcessDocument.builder()
                            .admissionProcess(process)
                            .documentType(documentType)
                            .name(doc.getName())
                            .description(doc.getDescription())
                            .isRequired(doc.isRequired())
                            .allowedFormats(doc.getAllowedFormats())
                            .maxSizeMb(doc.getMaxSizeMB())
                            .displayOrder(0)
                            .createdAt(OffsetDateTime.now())
                            .build());
                });
            }

            return AdmissionProcessResponseDTO.builder()
                    .admissionProcessId(process.getId())
                    .name(process.getName())
                    .status(process.getStatus().getName())
                    .academicYear(process.getAcademicYear())
                    .startDate(process.getStartDate().toString())
                    .endDate(process.getEndDate().toString())
                    .createdAt(process.getCreatedAt())
                    .createdBy(process.getCreatedBy().getId())
                    .build();

        } catch (ResourceNotFoundException | InvalidOperationException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidOperationException("Error actualizando el proceso de admisión: " + e.getMessage());
        }
    }

    @Transactional
    public AdmissionProcessStatusUpdateResponseDTO updateStatus(UUID admissionProcessId, AdmissionProcessStatusUpdateRequestDTO dto) {

        UUID userId = SecurityUtils.getCurrentUserId();
        AdmissionProcess process = admissionProcessRepository.findById(admissionProcessId)
                .orElseThrow(() -> new ResourceNotFoundException("Proceso de admisión no encontrado", ErrorCode.NOT_FOUND));

        if (!process.getTenantId().equals(TenantContext.getTenantId())) {
            throw new InvalidOperationException("El proceso no pertenece al tenant actual");
        }

        String newStatusCode = dto.getStatus().toUpperCase();
        StatusEntity newStatus = statusRepository.findByCode(newStatusCode)
                .orElseThrow(() -> new ResourceNotFoundException("Estado no encontrado", ErrorCode.NOT_FOUND));

        String currentStatusCode = process.getStatus().getCode();

        if (!isValidTransition(currentStatusCode, newStatusCode)) {
            throw new InvalidOperationException(
                    "Transición de estado inválida: " + currentStatusCode + " → " + newStatusCode
            );
        }

        if ((currentStatusCode.equals(StatusConstants.DRAFT) || currentStatusCode.equals(StatusConstants.PAUSED)) &&
                admissionApplicationRepository.existsByAdmissionProcessId(process.getId())) {
            throw new InvalidOperationException("No se puede cambiar el estado mientras existan solicitudes pendientes");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado", ErrorCode.NOT_FOUND));

        process.setStatus(newStatus);
        process.setUpdatedBy(user);
        process.setUpdatedAt(OffsetDateTime.now());
        admissionProcessRepository.save(process);

        if (newStatusCode.equals(StatusConstants.CLOSED)) {
//            notificationService.notifyProcessClosed(process, dto.getReason());
        }

        return AdmissionProcessStatusUpdateResponseDTO.builder()
                .admissionProcessId(process.getId())
                .previousStatus(currentStatusCode)
                .currentStatus(newStatusCode)
                .changedBy(userId)
                .changedAt(process.getUpdatedAt())
                .message("Estado actualizado exitosamente")
                .build();
    }

    private boolean isValidTransition(String current, String next) {
        return switch (current) {
            case StatusConstants.DRAFT -> next.equals(StatusConstants.ACTIVE);
            case StatusConstants.ACTIVE -> next.equals(StatusConstants.PAUSED) || next.equals(StatusConstants.CLOSED);
            case StatusConstants.PAUSED -> next.equals(StatusConstants.ACTIVE) || next.equals(StatusConstants.CLOSED);
            default -> false;
        };
    }


}
