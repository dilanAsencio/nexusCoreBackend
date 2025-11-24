package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.AcademicGradeCreateDto;
import com.nexuscore.academic.dto.AcademicGradeResponseDto;
import com.nexuscore.academic.dto.AcademicGradeUpdateDto;
import com.nexuscore.academic.dto.AcademicGradeStatisticsDto;
import com.nexuscore.academic.dto.EnrollmentStatusUpdateDto;
import com.nexuscore.academic.dto.GradeCapacityDto;
import com.nexuscore.academic.exception.GradeValidationException;
import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.AcademicLevel;
import com.nexuscore.academic.repository.AcademicGradeRepository;
import com.nexuscore.academic.repository.AcademicLevelRepository;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.service.CustomAttributeService;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.GradeValidationError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.math.BigDecimal;

/**
 * Service for academic grade management
 * 
 * Provides business logic for creating, reading, updating, and deleting
 * academic grades with proper validation and tenant isolation.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AcademicGradeService {

    private final AcademicGradeRepository academicGradeRepository;
    private final CustomAttributeService customAttributeService;
    private final AcademicLevelRepository academicLevelRepository;

    /**
     * Creates a new academic grade
     * 
     * @param createDto DTO containing academic grade data
     * @return Created academic grade response
     * @throws BusinessException if validation fails
     */
    public AcademicGradeResponseDto createAcademicGrade(AcademicGradeCreateDto createDto) {
        log.info("Creating academic grade: {}", createDto.getName());
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        validateCreateDto(createDto, tenantId);

        // Validate custom fields if provided
        if (createDto.getCustomFields() != null && !createDto.getCustomFields().isEmpty()) {
            customAttributeService.validateCustomFields("academic_grade", createDto.getCustomFields(), tenantId);
        }

        Integer gradeOrder = createDto.getGradeOrder();
        if (gradeOrder == null) {
            gradeOrder = academicGradeRepository.findNextGradeOrder(createDto.getAcademicLevelId(), tenantId);
        }

        validateAcademicGradeBusinessRules(
                createDto.getSanitizedCode(),
                gradeOrder,
                createDto.getAcademicLevelId(),
                createDto.getDefaultMaxCapacity(),
                0,
                tenantId,
                null
        );

        if (createDto.getCustomFields() != null && !createDto.getCustomFields().isEmpty()) {
            customAttributeService.validateCustomFields("academic_grade", createDto.getCustomFields(), tenantId);
        }

        UUID currentUserId = getCurrentUserId();

        AcademicGrade academicGrade = AcademicGrade.builder()
                .tenantId(tenantId)
                .academicLevelId(createDto.getAcademicLevelId())
                .name(createDto.getSanitizedName())
                .description(createDto.getSanitizedDescription())
                .code(createDto.getSanitizedCode())
                .gradeOrder(gradeOrder)
                .valor(createDto.getValor())
                .maxCapacity(createDto.getDefaultMaxCapacity())
                .currentEnrollment(0)
                .status(createDto.getDefaultStatus())
                .enrollmentOpen(createDto.getDefaultEnrollmentOpen())
                .customFields(createDto.getCustomFields())
                .isActive(true)
                .createdBy(currentUserId)
                .updatedBy(currentUserId)
                .build();

        AcademicGrade savedGrade = academicGradeRepository.save(academicGrade);
        log.info("Academic grade created successfully: {}", savedGrade.getId());

        return mapToResponseDto(savedGrade);
    }

    /**
     * Finds all academic grades for the current tenant with pagination
     * 
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> findAllAcademicGrades(Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding all academic grades for tenant: {}", tenantId);
        
        Page<AcademicGrade> academicGrades = academicGradeRepository.findByTenantIdAndIsActiveTrue(tenantId, pageable);
        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Finds all academic grades for a specific academic level
     * 
     * @param academicLevelId Academic level ID
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> findAcademicGradesByLevel(UUID academicLevelId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding academic grades for academic level: {} in tenant: {}", academicLevelId, tenantId);
        
        Page<AcademicGrade> academicGrades = academicGradeRepository.findByAcademicLevelIdAndTenantIdAndIsActiveTrue(academicLevelId, tenantId, pageable);
        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Finds an academic grade by ID
     * 
     * @param id Academic grade ID
     * @return Academic grade response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public AcademicGradeResponseDto findAcademicGradeById(UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding academic grade by ID: {} in tenant: {}", id, tenantId);
        
        AcademicGrade academicGrade = academicGradeRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("Academic grade not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException("AcademicGrade", id.toString(), ErrorCode.GRADE_002);
                });

        return mapToResponseDto(academicGrade);
    }

    /**
     * Finds all active academic grades for an academic level as a list
     * 
     * @param academicLevelId Academic level ID
     * @return List of academic grade responses
     */
    @Transactional(readOnly = true)
    public List<AcademicGradeResponseDto> findActiveAcademicGradesByLevel(UUID academicLevelId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding active academic grades for academic level: {} in tenant: {}", academicLevelId, tenantId);
        
        List<AcademicGrade> academicGrades = academicGradeRepository.findByAcademicLevelIdAndTenantIdAndIsActiveTrueOrderByGradeOrder(academicLevelId, tenantId);
        return academicGrades.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Searches academic grades by name or code
     * 
     * @param search Search term
     * @param academicLevelId Optional academic level ID to filter by
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> searchAcademicGrades(String search, UUID academicLevelId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Searching academic grades with term: '{}' for academic level: {} in tenant: {}", search, academicLevelId, tenantId);
        
        Page<AcademicGrade> academicGrades;
        if (academicLevelId != null) {
            academicGrades = academicGradeRepository.searchByAcademicLevelAndTenant(academicLevelId, tenantId, search, pageable);
        } else {
            academicGrades = academicGradeRepository.searchByTenant(tenantId, search, pageable);
        }

        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Searches academic grades by price range
     * 
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @param academicLevelId Optional academic level ID to filter by
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> searchAcademicGradesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, UUID academicLevelId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Searching academic grades by price range: {} - {} for academic level: {} in tenant: {}", minPrice, maxPrice, academicLevelId, tenantId);
        
        Page<AcademicGrade> academicGrades;
        if (academicLevelId != null) {
            academicGrades = academicGradeRepository.findByPriceRangeAndLevel(minPrice, maxPrice, academicLevelId, tenantId, pageable);
        } else {
            academicGrades = academicGradeRepository.findByPriceRange(minPrice, maxPrice, tenantId, pageable);
        }

        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Searches academic grades with prices above a certain amount
     * 
     * @param minPrice Minimum price
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> searchAcademicGradesByMinPrice(BigDecimal minPrice, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Searching academic grades with minimum price: {} in tenant: {}", minPrice, tenantId);
        
        Page<AcademicGrade> academicGrades = academicGradeRepository.findByMinPrice(minPrice, tenantId, pageable);
        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Searches academic grades with prices below a certain amount
     * 
     * @param maxPrice Maximum price
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> searchAcademicGradesByMaxPrice(BigDecimal maxPrice, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Searching academic grades with maximum price: {} in tenant: {}", maxPrice, tenantId);
        
        Page<AcademicGrade> academicGrades = academicGradeRepository.findByMaxPrice(maxPrice, tenantId, pageable);
        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Gets the form schema for academic grade creation
     * 
     * @return Form schema object
     */
    public Object getFormSchema() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        // Get dynamic custom fields from CustomAttributeService
        List<Map<String, Object>> customAttributes = customAttributeService.getCustomAttributesForEntity("academic_grade", tenantId);
        
        List<Map<String, Object>> fields = new ArrayList<>(List.of(
            Map.of(
                "name", "academicLevelId",
                "label", "Nivel Académico",
                "type", "select",
                "required", true,
                "placeholder", "Seleccione un nivel académico"
            ),
            Map.of(
                "name", "name",
                "label", "Nombre del Grado",
                "type", "text",
                "required", true,
                "placeholder", "Ej: Primero, Segundo, Tercero"
            ),
            Map.of(
                "name", "description",
                "label", "Descripción",
                "type", "textarea",
                "required", false,
                "placeholder", "Descripción opcional del grado académico"
            ),
            Map.of(
                "name", "code",
                "label", "Código",
                "type", "text",
                "required", true,
                "placeholder", "Ej: 1°, 2°, 3°"
            ),
            Map.of(
                "name", "gradeOrder",
                "label", "Orden del Grado",
                "type", "number",
                "required", false,
                "placeholder", "Orden de aparición (se auto-asigna si no se especifica)"
            ),
            Map.of(
                "name", "valor",
                "label", "Precio",
                "type", "number",
                "required", false,
                "placeholder", "Ej: 100.00, 150.50"
            ),
            Map.of(
                "name", "maxCapacity",
                "label", "Capacidad Máxima",
                "type", "number",
                "required", false,
                "placeholder", "Número máximo de estudiantes (por defecto: 30)"
            ),
            Map.of(
                "name", "status",
                "label", "Estado",
                "type", "select",
                "required", false,
                "options", List.of(
                    Map.of("value", "active", "label", "Activo"),
                    Map.of("value", "inactive", "label", "Inactivo"),
                    Map.of("value", "draft", "label", "Borrador")
                )
            ),
            Map.of(
                "name", "enrollmentOpen",
                "label", "Matrícula Abierta",
                "type", "checkbox",
                "required", false,
                "default", true
            )
        ));

        for (Map<String, Object> customAttr : customAttributes) {
            String fieldName = "customFields." + customAttr.get("name");
            String label = (String) customAttr.get("label");
            String type = (String) customAttr.get("type");
            Boolean required = (Boolean) customAttr.get("required");
            
            Map<String, Object> field = new HashMap<>();
            field.put("name", fieldName);
            field.put("label", label);
            field.put("type", type);
            field.put("required", required != null ? required : false);
            
            if (customAttr.containsKey("validation")) {
                field.put("validation", customAttr.get("validation"));
            }
            
            if ("select".equals(type) && customAttr.containsKey("options")) {
                field.put("options", customAttr.get("options"));
            }
            
            fields.add(field);
        }

        return Map.of(
            "fields", fields,
            "validation", Map.of(
                "name", Map.of(
                    "minLength", 2,
                    "maxLength", 100,
                    "required", true
                ),
                "code", Map.of(
                    "minLength", 2,
                    "maxLength", 50,
                    "required", true
                ),
                "gradeOrder", Map.of(
                    "min", 0,
                    "type", "number"
                ),
                "valor", Map.of(
                    "min", 0,
                    "type", "number",
                    "step", 0.01
                ),
                "maxCapacity", Map.of(
                    "min", 1,
                    "type", "number"
                )
            )
        );
    }

    /**
     * Updates an existing academic grade
     * 
     * @param id Academic grade ID
     * @param updateDto DTO containing update data
     * @return Updated academic grade response
     * @throws AcademicGradeNotFoundException if not found
     * @throws DuplicateAcademicGradeException if duplicate code or grade order
     */
    public AcademicGradeResponseDto updateAcademicGrade(UUID id, AcademicGradeUpdateDto updateDto) {
        log.info("Updating academic grade with ID: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        AcademicGrade academicGrade = academicGradeRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("Academic grade not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException("AcademicGrade", id.toString(), ErrorCode.GRADE_002);
                });

        String finalCode = updateDto.getSanitizedCode() != null ? updateDto.getSanitizedCode() : academicGrade.getCode();
        Integer finalGradeOrder = updateDto.getGradeOrder() != null ? updateDto.getGradeOrder() : academicGrade.getGradeOrder();
        UUID finalLevelId = updateDto.getAcademicLevelId() != null ? updateDto.getAcademicLevelId() : academicGrade.getAcademicLevelId();
        Integer finalMaxCapacity = updateDto.getMaxCapacity() != null ? updateDto.getMaxCapacity() : academicGrade.getMaxCapacity();
        Integer finalEnrollment = academicGrade.getCurrentEnrollment();

        validateAcademicGradeBusinessRules(
                finalCode,
                finalGradeOrder,
                finalLevelId,
                finalMaxCapacity,
                finalEnrollment,
                tenantId,
                id
        );

        if (updateDto.getCustomFields() != null) {
            customAttributeService.validateCustomFields("academic_grade", updateDto.getCustomFields(), tenantId);
        }

        validateUpdateDto(updateDto, tenantId, id);

        if (updateDto.getCustomFields() != null) {
            customAttributeService.validateCustomFields("academic_grade", updateDto.getCustomFields(), tenantId);
        }

        updateAcademicGradeFields(academicGrade, updateDto);
        
        academicGrade.setUpdatedAt(LocalDateTime.now());
        academicGrade.setUpdatedBy(getCurrentUserId());

        AcademicGrade savedGrade = academicGradeRepository.save(academicGrade);
        log.info("Academic grade updated successfully: {}", savedGrade.getId());

        return mapToResponseDto(savedGrade);
    }

    /**
     * Updates enrollment status for an academic grade
     * 
     * @param id Academic grade ID
     * @param enrollmentDto DTO containing enrollment status update
     * @return Updated academic grade response
     * @throws AcademicGradeNotFoundException if not found
     */
    public AcademicGradeResponseDto updateEnrollmentStatus(UUID id, EnrollmentStatusUpdateDto enrollmentDto) {
        log.info("Updating enrollment status for academic grade with ID: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        AcademicGrade academicGrade = academicGradeRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("Academic grade not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException("AcademicGrade", id.toString(), ErrorCode.GRADE_002);
                });

        academicGrade.setEnrollmentOpen(enrollmentDto.getEnrollmentOpen());
        academicGrade.setUpdatedAt(LocalDateTime.now());
        academicGrade.setUpdatedBy(getCurrentUserId());

        AcademicGrade savedGrade = academicGradeRepository.save(academicGrade);
        log.info("Enrollment status updated successfully for grade: {}", savedGrade.getId());

        return mapToResponseDto(savedGrade);
    }

    /**
     * Deletes an academic grade (soft delete)
     * 
     * @param id Academic grade ID
     * @throws AcademicGradeNotFoundException if not found
     * @throws AcademicGradeHasStudentsException if has enrolled students
     */
    public void deleteAcademicGrade(UUID id) {
        log.info("Deleting academic grade with ID: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        AcademicGrade academicGrade = academicGradeRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("Academic grade not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException("AcademicGrade", id.toString(), ErrorCode.GRADE_002);
                });

        validateConstraints(academicGrade);

        academicGrade.setIsActive(false);
        academicGrade.setUpdatedAt(LocalDateTime.now());
        academicGrade.setUpdatedBy(getCurrentUserId());

        academicGradeRepository.save(academicGrade);
        log.info("Academic grade soft deleted successfully: {}", id);
    }

    /**
     * Searches academic grades by custom field value
     * 
     * @param jsonPath JSON path to the custom field (e.g., "$.custom_field_name")
     * @param value Value to search for
     * @param academicLevelId Optional academic level ID to filter by
     * @param pageable Pagination parameters
     * @return Page of academic grade responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicGradeResponseDto> searchByCustomField(String jsonPath, String value, UUID academicLevelId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Searching academic grades by custom field: {} = {} for level: {} in tenant: {}", jsonPath, value, academicLevelId, tenantId);
        
        Page<AcademicGrade> academicGrades;
        if (academicLevelId != null) {
            academicGrades = academicGradeRepository.findByCustomFieldAndLevel(academicLevelId, tenantId, jsonPath, value, pageable);
        } else {
            academicGrades = academicGradeRepository.findByCustomField(tenantId, jsonPath, value, pageable);
        }

        return academicGrades.map(this::mapToResponseDto);
    }

    /**
     * Gets academic grade statistics
     * 
     * @return Academic grade statistics
     */
    @Transactional(readOnly = true)
    public AcademicGradeStatisticsDto getAcademicGradeStatistics() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Getting academic grade statistics for tenant: {}", tenantId);

        Long totalAcademicGrades = academicGradeRepository.countByTenantId(tenantId);
        Long activeAcademicGrades = academicGradeRepository.countByTenantIdAndIsActiveTrue(tenantId);
        Long inactiveAcademicGrades = totalAcademicGrades - activeAcademicGrades;

        // Calculate capacity statistics
        Long totalCapacity = academicGradeRepository.sumMaxCapacityByTenantId(tenantId);
        Long totalEnrollment = academicGradeRepository.sumCurrentEnrollmentByTenantId(tenantId);
        Long totalAvailableCapacity = totalCapacity - totalEnrollment;
        Double averageEnrollmentPercentage = totalCapacity > 0 ? (double) totalEnrollment / totalCapacity : 0.0;

        // Count grades by status
        Long fullGrades = academicGradeRepository.countFullGradesByTenantId(tenantId);
        Long gradesWithAvailableCapacity = academicGradeRepository.countGradesWithAvailableCapacityByTenantId(tenantId);
        Long gradesWithEnrollmentOpen = academicGradeRepository.countGradesWithEnrollmentOpenByTenantId(tenantId);
        Long gradesWithEnrollmentClosed = activeAcademicGrades - gradesWithEnrollmentOpen;

        // Get recent activity
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        Long gradesCreatedLast30Days = academicGradeRepository.countByTenantIdAndCreatedAtAfter(tenantId, thirtyDaysAgo);
        Long gradesUpdatedLast30Days = academicGradeRepository.countByTenantIdAndUpdatedAtAfter(tenantId, thirtyDaysAgo);

        AcademicGradeStatisticsDto.RecentActivityDto recentActivity = AcademicGradeStatisticsDto.RecentActivityDto.builder()
                .gradesCreatedLast30Days(gradesCreatedLast30Days)
                .gradesUpdatedLast30Days(gradesUpdatedLast30Days)
                .gradesDeactivatedLast30Days(0L) // TODO: Implement if needed
                .recentlyModifiedGrades(List.of()) // TODO: Implement if needed
                .build();

        // Get top grades by enrollment
        List<AcademicGradeStatisticsDto.AcademicGradeEnrollmentDto> topGradesByEnrollment = 
                academicGradeRepository.findTopGradesByEnrollmentByTenantId(tenantId, 5)
                .stream()
                .map(grade -> AcademicGradeStatisticsDto.AcademicGradeEnrollmentDto.builder()
                        .gradeId(grade.getId().toString())
                        .gradeName(grade.getName())
                        .gradeCode(grade.getCode())
                        .academicLevelName("") // TODO: Get from academic level
                        .maxCapacity(grade.getMaxCapacity())
                        .currentEnrollment(grade.getCurrentEnrollment())
                        .availableCapacity(grade.getAvailableCapacity())
                        .enrollmentPercentage(grade.getEnrollmentPercentage())
                        .enrollmentStatus(grade.getEnrollmentStatus())
                        .build())
                .collect(Collectors.toList());

        return AcademicGradeStatisticsDto.builder()
                .totalAcademicGrades(totalAcademicGrades)
                .activeAcademicGrades(activeAcademicGrades)
                .inactiveAcademicGrades(inactiveAcademicGrades)
                .gradesWithEnrollmentOpen(gradesWithEnrollmentOpen)
                .gradesWithEnrollmentClosed(gradesWithEnrollmentClosed)
                .totalCapacity(totalCapacity)
                .totalEnrollment(totalEnrollment)
                .totalAvailableCapacity(totalAvailableCapacity)
                .averageEnrollmentPercentage(averageEnrollmentPercentage)
                .fullGrades(fullGrades)
                .gradesWithAvailableCapacity(gradesWithAvailableCapacity)
                .gradesByAcademicLevel(new HashMap<>()) // TODO: Implement
                .enrollmentByAcademicLevel(new HashMap<>()) // TODO: Implement
                .averageEnrollmentByLevel(new HashMap<>()) // TODO: Implement
                .gradesByStatus(new HashMap<>()) // TODO: Implement
                .enrollmentByStatus(new HashMap<>()) // TODO: Implement
                .gradesByCapacity(new HashMap<>()) // TODO: Implement
                .enrollmentByCapacityRange(new HashMap<>()) // TODO: Implement
                .topGradesByEnrollment(topGradesByEnrollment)
                .gradesWithHighestCapacity(List.of()) // TODO: Implement
                .recentActivity(recentActivity)
                .performanceMetrics(AcademicGradeStatisticsDto.PerformanceMetricsDto.builder()
                        .averageCapacityUtilization(averageEnrollmentPercentage)
                        .enrollmentGrowthRate(0.0) // TODO: Calculate
                        .gradesAtRiskOfOverflow(0L) // TODO: Calculate
                        .gradesUnderutilized(0L) // TODO: Calculate
                        .enrollmentTrends(new HashMap<>()) // TODO: Implement
                        .build())
                .build();
    }

    /**
     * Gets grade capacity information
     * 
     * @param gradeId Academic grade ID
     * @return Grade capacity information
     * @throws AcademicGradeNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public GradeCapacityDto getGradeCapacity(UUID gradeId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Getting grade capacity for grade: {} in tenant: {}", gradeId, tenantId);
        
        AcademicGrade academicGrade = academicGradeRepository.findByIdAndTenantId(gradeId, tenantId)
                .orElseThrow(() -> {
                    log.warn("Academic grade not found with ID {} for tenant {}", gradeId, tenantId);
                    return new ResourceNotFoundException("AcademicGrade", gradeId.toString(), ErrorCode.GRADE_002);
                });

        return GradeCapacityDto.builder()
                .gradeId(academicGrade.getId())
                .gradeName(academicGrade.getName())
                .gradeCode(academicGrade.getCode())
                .academicLevelId(academicGrade.getAcademicLevelId())
                .academicLevelName("") // TODO: Get from academic level
                .maxCapacity(academicGrade.getMaxCapacity())
                .currentEnrollment(academicGrade.getCurrentEnrollment())
                .availableCapacity(academicGrade.getAvailableCapacity())
                .enrollmentPercentage(academicGrade.getEnrollmentPercentage())
                .enrollmentOpen(academicGrade.getEnrollmentOpen())
                .isActive(academicGrade.getIsActive())
                .build();
    }

    /**
     * Validates constraints before deletion
     * 
     * @param academicGrade Academic grade to validate
     * @throws AcademicGradeHasStudentsException if has enrolled students
     */
    private void validateConstraints(AcademicGrade academicGrade) {
        Long studentCount = academicGradeRepository.countStudentsByGradeId(academicGrade.getId());
        if (studentCount > 0) {
            log.warn("Cannot delete academic grade {} - has {} enrolled students", academicGrade.getId(), studentCount);
            throw new BusinessException(
                    "Cannot delete academic grade with " + studentCount + " enrolled students",
                    ErrorCode.GRADE_003);
        }
    }

    /**
     * Validates the update DTO
     * 
     * @param updateDto DTO to validate
     * @param tenantId Tenant ID
     * @param excludeId ID to exclude from duplicate checks
     * @throws DuplicateAcademicGradeException if duplicate code or grade order
     */
    private void validateUpdateDto(AcademicGradeUpdateDto updateDto, UUID tenantId, UUID excludeId) {
        if (updateDto.getCode() != null) {
            if (academicGradeRepository.existsByCodeAndTenantIdAndIdNot(
                    updateDto.getSanitizedCode(), tenantId, excludeId)) {
                log.warn("Duplicate academic grade code: {} for tenant {}", updateDto.getSanitizedCode(), tenantId);
                throw new BusinessException(
                        "Academic grade with code '" + updateDto.getSanitizedCode() + "' already exists",
                        ErrorCode.GRADE_001);
            }
        }

        if (updateDto.getGradeOrder() != null) {
            if (academicGradeRepository.existsByGradeOrderAndTenantIdAndIdNot(
                    updateDto.getGradeOrder(), tenantId, excludeId)) {
                log.warn("Duplicate academic grade order: {} for tenant {}", updateDto.getGradeOrder(), tenantId);
                throw new BusinessException(
                        "Academic grade with order " + updateDto.getGradeOrder() + " already exists",
                        ErrorCode.GRADE_001);
            }
        }

        // Validate capacity constraints
        if (updateDto.getMaxCapacity() != null) {
            AcademicGrade currentGrade = academicGradeRepository.findById(excludeId).orElse(null);
            if (currentGrade != null && updateDto.getMaxCapacity() < currentGrade.getCurrentEnrollment()) {
                log.warn("Cannot reduce grade {} capacity to {} - current enrollment is {}", 
                        excludeId, updateDto.getMaxCapacity(), currentGrade.getCurrentEnrollment());
                throw new BusinessException(
                        "Cannot reduce capacity to " + updateDto.getMaxCapacity() + 
                        " when current enrollment is " + currentGrade.getCurrentEnrollment(),
                        ErrorCode.GRADE_003);
            }
        }
    }

    /**
     * Updates academic grade fields from DTO
     * 
     * @param academicGrade Academic grade to update
     * @param updateDto DTO containing update data
     */
    private void updateAcademicGradeFields(AcademicGrade academicGrade, AcademicGradeUpdateDto updateDto) {
        if (updateDto.getAcademicLevelId() != null) {
            academicGrade.setAcademicLevelId(updateDto.getAcademicLevelId());
        }
        if (updateDto.getSanitizedName() != null) {
            academicGrade.setName(updateDto.getSanitizedName());
        }
        if (updateDto.getSanitizedDescription() != null) {
            academicGrade.setDescription(updateDto.getSanitizedDescription());
        }
        if (updateDto.getSanitizedCode() != null) {
            academicGrade.setCode(updateDto.getSanitizedCode());
        }
        if (updateDto.getGradeOrder() != null) {
            academicGrade.setGradeOrder(updateDto.getGradeOrder());
        }
        if (updateDto.getValor() != null) {
            academicGrade.setValor(updateDto.getValor());
        }
        if (updateDto.getMaxCapacity() != null) {
            academicGrade.setMaxCapacity(updateDto.getMaxCapacity());
        }
        if (updateDto.getStatus() != null) {
            academicGrade.setStatus(updateDto.getStatus());
        }
//        if (updateDto.getEnrollmentOpen() != null) {
//            academicGrade.setEnrollmentOpen(updateDto.getEnrollmentOpen());
//        }
        if (updateDto.getIsActive() != null) {
            academicGrade.setIsActive(updateDto.getIsActive());
        }
        if (updateDto.getCustomFields() != null) {
            academicGrade.setCustomFields(updateDto.getCustomFields());
        }
    }

    // ==========================================
    // PRIVATE HELPER METHODS
    // ==========================================

    /**
     * Validates the create DTO
     * 
     * @param createDto DTO to validate
     * @param tenantId Tenant ID
     * @throws BusinessException if validation fails
     */
    private void validateCreateDto(AcademicGradeCreateDto createDto, UUID tenantId) {
        if (!createDto.isValid()) {
            throw new BusinessException("Los datos del grado académico no son válidos");
        }
        if (academicGradeRepository.existsByCodeAndAcademicLevelIdAndTenantId(
                createDto.getSanitizedCode(), createDto.getAcademicLevelId(), tenantId)) {
            log.warn("Duplicate academic grade code: {} for level {} and tenant {}", 
                    createDto.getSanitizedCode(), createDto.getAcademicLevelId(), tenantId);
            throw new BusinessException(
                    "Ya existe un grado académico con el código: " + createDto.getSanitizedCode(),
                    ErrorCode.GRADE_001);
        }
        if (createDto.getGradeOrder() != null && 
            academicGradeRepository.existsByGradeOrderAndAcademicLevelIdAndTenantId(
                createDto.getGradeOrder(), createDto.getAcademicLevelId(), tenantId)) {
            log.warn("Duplicate academic grade order: {} for level {} and tenant {}", 
                    createDto.getGradeOrder(), createDto.getAcademicLevelId(), tenantId);
            throw new BusinessException(
                    "Ya existe un grado académico con el orden: " + createDto.getGradeOrder(),
                    ErrorCode.GRADE_001);
        }
    }

    /**
     * Maps an AcademicGrade entity to AcademicGradeResponseDto
     * 
     * @param academicGrade Entity to map
     * @return Response DTO
     */
    private AcademicGradeResponseDto mapToResponseDto(AcademicGrade academicGrade) {
        return AcademicGradeResponseDto.builder()
                .id(academicGrade.getId())
                .tenantId(academicGrade.getTenantId())
                .academicLevelId(academicGrade.getAcademicLevelId())
                .name(academicGrade.getName())
                .description(academicGrade.getDescription())
                .code(academicGrade.getCode())
                .gradeOrder(academicGrade.getGradeOrder())
                .valor(academicGrade.getValor())
                .maxCapacity(academicGrade.getMaxCapacity())
                .currentEnrollment(academicGrade.getCurrentEnrollment())
                .availableCapacity(academicGrade.getAvailableCapacity())
                .enrollmentPercentage(academicGrade.getEnrollmentPercentage())
                .status(academicGrade.getStatus())
                .enrollmentOpen(academicGrade.getEnrollmentOpen())
                .isActive(academicGrade.getIsActive())
                .isFull(academicGrade.isFull())
                .canEnroll(academicGrade.canEnroll())
                .customFields(academicGrade.getCustomFields())
                .createdAt(academicGrade.getCreatedAt())
                .updatedAt(academicGrade.getUpdatedAt())
                .createdBy(academicGrade.getCreatedBy())
                .updatedBy(academicGrade.getUpdatedBy())
                .build();
    }

    /**
     * Gets the current user ID from security context
     * 
     * @return Current user ID or null if not available
     */
    private UUID getCurrentUserId() {
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof com.nexuscore.auth.security.CustomUserPrincipal) {
                return ((com.nexuscore.auth.security.CustomUserPrincipal) authentication.getPrincipal()).getId();
            }
        } catch (Exception e) {
            log.warn("Could not get current user ID: {}", e.getMessage());
        }
        return null;
    }


    /**
     * Método central para validar reglas de negocio (AC-1) de AcademicGrade.
     * Lanza GradeValidationException (AC-3) si falla.
     *
     * @param currentGradeId ID del grado actual (null en 'create', poblado en 'update')
     */
    private void validateAcademicGradeBusinessRules(
            String code,
            Integer gradeOrder,
            UUID academicLevelId,
            Integer maxCapacity,
            Integer currentEnrollment,
            UUID tenantId,
            UUID currentGradeId) {

        log.debug("Validando reglas de negocio para Grado. Código: {}, Orden: {}, Nivel: {}, Capacidad: {}",
                code, gradeOrder, academicLevelId, maxCapacity);

        // AC-1: Nivel activo (requiere academicLevelRepository)
        validateAcademicLevel(academicLevelId);

        // AC-1: Capacidad válida y Enrollment válido
        validateCapacity(maxCapacity, currentEnrollment);

        // AC-1: Unicidad de 'code' por Nivel y Tenant
        validateCodeUniqueness(code, academicLevelId, tenantId, currentGradeId);

        // AC-1: Secuencialidad (Unicidad) de 'grade_order' por Nivel
        validateGradeOrderUniqueness(gradeOrder, academicLevelId, tenantId, currentGradeId);
    }

    /**
     * AC-1: Nivel activo: academic_level_id debe existir y tener is_active = true
     */
    private void validateAcademicLevel(UUID academicLevelId) {
        if (academicLevelId == null) {
            throw new GradeValidationException(
                    GradeValidationError.ACADEMIC_LEVEL_NOT_FOUND,
                    "El Nivel Académico (academicLevelId) no puede ser nulo.");
        }

        AcademicLevel level = academicLevelRepository.findById(academicLevelId)
                .orElseThrow(() -> new GradeValidationException(
                        GradeValidationError.ACADEMIC_LEVEL_NOT_FOUND,
                        "Nivel académico no encontrado con id: " + academicLevelId));

        if (!Boolean.TRUE.equals(level.getIsActive())) {
            throw new GradeValidationException(
                    GradeValidationError.INACTIVE_ACADEMIC_LEVEL,
                    "El nivel académico '" + level.getName() + "' (ID: " + academicLevelId + ") no está activo.");
        }
    }

    /**
     * AC-1: Capacidad válida: max_capacity > 0
     * AC-1: Enrollment válido: current_enrollment <= max_capacity
     */
    private void validateCapacity(Integer maxCapacity, Integer currentEnrollment) {
        if (maxCapacity == null || maxCapacity <= 0) {
            throw new GradeValidationException(
                    GradeValidationError.INVALID_CAPACITY,
                    "La capacidad máxima (maxCapacity) debe ser mayor a 0. Valor recibido: " + maxCapacity);
        }
        if (currentEnrollment != null && currentEnrollment > maxCapacity) {
            throw new GradeValidationException(
                    GradeValidationError.ENROLLMENT_EXCEEDS_CAPACITY,
                    "El número de inscritos (" + currentEnrollment +
                            ") no puede exceder la capacidad máxima (" + maxCapacity + ").");
        }
    }

    /**
     * AC-1: Unicidad: code debe ser único dentro del mismo nivel académico y tenant
     */
    private void validateCodeUniqueness(String code, UUID academicLevelId, UUID tenantId, UUID currentGradeId) {
        if (code == null || code.isBlank()) {
            throw new GradeValidationException(GradeValidationError.DUPLICATE_GRADE_CODE, "El código (code) no puede estar vacío.");
        }

        boolean isDuplicate;
        if (currentGradeId == null) {
            // --- Modo Creación ---
            isDuplicate = academicGradeRepository.existsByCodeAndAcademicLevelIdAndTenantId(
                    code, academicLevelId, tenantId);
        } else {
            // --- Modo Actualización ---
            // (Corrige bug: usa el método correcto que filtra por academicLevelId)
            isDuplicate = academicGradeRepository.existsByCodeAndAcademicLevelIdAndTenantIdAndIdNot(
                    code, academicLevelId, tenantId, currentGradeId);
        }

        if (isDuplicate) {
            throw new GradeValidationException(
                    GradeValidationError.DUPLICATE_GRADE_CODE,
                    "El código de grado '" + code + "' ya existe para este nivel académico.");
        }
    }

    /**
     * AC-1: Secuencialidad: grade_order debe ser único dentro del mismo academic_level_id
     */
    private void validateGradeOrderUniqueness(Integer gradeOrder, UUID academicLevelId, UUID tenantId, UUID currentGradeId) {
        if (gradeOrder == null) {
            throw new GradeValidationException(GradeValidationError.DUPLICATE_GRADE_ORDER, "El orden del grado (gradeOrder) no puede ser nulo.");
        }

        boolean isDuplicate;
        if (currentGradeId == null) {
            // --- Modo Creación ---
            isDuplicate = academicGradeRepository.existsByGradeOrderAndAcademicLevelIdAndTenantId(
                    gradeOrder, academicLevelId, tenantId);
        } else {
            // --- Modo Actualización ---
            // (Corrige bug: usa el método correcto que filtra por academicLevelId)
            isDuplicate = academicGradeRepository.existsByGradeOrderAndAcademicLevelIdAndTenantIdAndIdNot(
                    gradeOrder, academicLevelId, tenantId, currentGradeId);
        }

        if (isDuplicate) {
            throw new GradeValidationException(
                    GradeValidationError.DUPLICATE_GRADE_ORDER,
                    "El orden de grado '" + gradeOrder + "' ya está en uso para este nivel académico.");
        }
    }
}
