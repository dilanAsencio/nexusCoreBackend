package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.AcademicLevelCreateDto;
import com.nexuscore.academic.dto.AcademicLevelResponseDto;
import com.nexuscore.academic.dto.AcademicLevelUpdateDto;
import com.nexuscore.academic.dto.AcademicLevelStatisticsDto;
import com.nexuscore.academic.exception.AcademicLevelNotFoundException;
import com.nexuscore.academic.exception.AcademicLevelHasDependenciesException;
import com.nexuscore.academic.exception.DuplicateAcademicLevelException;
import com.nexuscore.academic.model.AcademicLevel;
import com.nexuscore.academic.repository.AcademicLevelRepository;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.HashMap;

/**
 * Service for academic level management
 * 
 * Provides business logic for creating, reading, updating, and deleting
 * academic levels with proper validation and tenant isolation.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AcademicLevelService {

    private final AcademicLevelRepository academicLevelRepository;

    /**
     * Creates a new academic level
     * 
     * @param createDto DTO containing academic level data
     * @return Created academic level response
     * @throws BusinessException if validation fails
     */
    public AcademicLevelResponseDto createAcademicLevel(AcademicLevelCreateDto createDto) {
        log.info("Creating academic level: {}", createDto.getName());
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        validateCreateDto(createDto, tenantId);

        Integer levelOrder = createDto.getLevelOrder();
        if (levelOrder == null) {
            levelOrder = academicLevelRepository.findNextLevelOrder(createDto.getCampusId(), tenantId);
        }

        UUID currentUserId = getCurrentUserId();

        AcademicLevel academicLevel = AcademicLevel.builder()
                .tenantId(tenantId)
                .campusId(createDto.getCampusId())
                .name(createDto.getSanitizedName())
                .description(createDto.getSanitizedDescription())
                .code(createDto.getSanitizedCode())
                .levelOrder(levelOrder)
                .status(createDto.getStatus() != null ? createDto.getStatus() : "active")
                .isActive(true)
                .createdBy(currentUserId)
                .updatedBy(currentUserId)
                .build();

        AcademicLevel savedLevel = academicLevelRepository.save(academicLevel);
        log.info("Academic level created successfully: {}", savedLevel.getId());

        return mapToResponseDto(savedLevel);
    }

    /**
     * Finds all academic levels for the current tenant with pagination
     * 
     * @param pageable Pagination parameters
     * @return Page of academic level responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicLevelResponseDto> findAllAcademicLevels(Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding all academic levels for tenant: {}", tenantId);
        
        Page<AcademicLevel> academicLevels = academicLevelRepository.findByTenantIdAndIsActiveTrue(tenantId, pageable);
        return academicLevels.map(this::mapToResponseDto);
    }

    /**
     * Finds all academic levels for a specific campus
     * 
     * @param campusId Campus ID
     * @param pageable Pagination parameters
     * @return Page of academic level responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicLevelResponseDto> findAcademicLevelsByCampus(UUID campusId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding academic levels for campus: {} in tenant: {}", campusId, tenantId);
        
        Page<AcademicLevel> academicLevels = academicLevelRepository.findByCampusIdAndTenantIdAndIsActiveTrue(campusId, tenantId, pageable);
        return academicLevels.map(this::mapToResponseDto);
    }

    /**
     * Finds an academic level by ID
     * 
     * @param id Academic level ID
     * @return Academic level response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public AcademicLevelResponseDto findAcademicLevelById(UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding academic level by ID: {} in tenant: {}", id, tenantId);
        
        AcademicLevel academicLevel = academicLevelRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Nivel académico no encontrado con ID: " + id));

        return mapToResponseDto(academicLevel);
    }

    /**
     * Finds an academic level by ID and campus
     * 
     * @param id Academic level ID
     * @param campusId Campus ID
     * @return Academic level response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public AcademicLevelResponseDto findAcademicLevelByIdAndCampus(UUID id, UUID campusId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding academic level by ID: {} and campus: {} in tenant: {}", id, campusId, tenantId);
        
        AcademicLevel academicLevel = academicLevelRepository.findByIdAndCampusIdAndTenantId(id, campusId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Nivel académico no encontrado con ID: " + id + " en el campus: " + campusId));

        return mapToResponseDto(academicLevel);
    }

    /**
     * Finds all active academic levels for a campus as a list
     * 
     * @param campusId Campus ID
     * @return List of academic level responses
     */
    @Transactional(readOnly = true)
    public List<AcademicLevelResponseDto> findActiveAcademicLevelsByCampus(UUID campusId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Finding active academic levels for campus: {} in tenant: {}", campusId, tenantId);
        
        List<AcademicLevel> academicLevels = academicLevelRepository.findByCampusIdAndTenantIdAndIsActiveTrueOrderByLevelOrder(campusId, tenantId);
        return academicLevels.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Searches academic levels by name or code
     * 
     * @param search Search term
     * @param campusId Optional campus ID to filter by
     * @param pageable Pagination parameters
     * @return Page of academic level responses
     */
    @Transactional(readOnly = true)
    public Page<AcademicLevelResponseDto> searchAcademicLevels(String search, UUID campusId, Pageable pageable) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Searching academic levels with term: '{}' for campus: {} in tenant: {}", search, campusId, tenantId);
        
        Page<AcademicLevel> academicLevels;
        if (campusId != null) {
            academicLevels = academicLevelRepository.searchByCampusAndTenant(campusId, tenantId, search, pageable);
        } else {
            academicLevels = academicLevelRepository.searchByTenant(tenantId, search, pageable);
        }

        return academicLevels.map(this::mapToResponseDto);
    }

    /**
     * Updates an existing academic level
     * 
     * @param id Academic level ID
     * @param updateDto DTO containing update data
     * @return Updated academic level response
     * @throws AcademicLevelNotFoundException if not found
     * @throws DuplicateAcademicLevelException if duplicate code or grade order
     */
    public AcademicLevelResponseDto updateAcademicLevel(UUID id, AcademicLevelUpdateDto updateDto) {
        log.info("Updating academic level with ID: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        AcademicLevel academicLevel = academicLevelRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new AcademicLevelNotFoundException(id));

        validateUpdateDto(updateDto, tenantId, id);
        updateAcademicLevelFields(academicLevel, updateDto);
        
        academicLevel.setUpdatedAt(LocalDateTime.now());
        academicLevel.setUpdatedBy(getCurrentUserId());

        AcademicLevel savedLevel = academicLevelRepository.save(academicLevel);
        log.info("Academic level updated successfully: {}", savedLevel.getId());

        return mapToResponseDto(savedLevel);
    }

    /**
     * Deletes an academic level (soft delete)
     * 
     * @param id Academic level ID
     * @throws AcademicLevelNotFoundException if not found
     * @throws AcademicLevelHasDependenciesException if has dependencies
     */
    public void deleteAcademicLevel(UUID id) {
        log.info("Deleting academic level with ID: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        AcademicLevel academicLevel = academicLevelRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new AcademicLevelNotFoundException(id));

        validateConstraints(academicLevel);

        academicLevel.setIsActive(false);
        academicLevel.setUpdatedAt(LocalDateTime.now());
        academicLevel.setUpdatedBy(getCurrentUserId());

        academicLevelRepository.save(academicLevel);
        log.info("Academic level soft deleted successfully: {}", id);
    }

    /**
     * Gets academic level statistics
     * 
     * @return Academic level statistics
     */
    @Transactional(readOnly = true)
    public AcademicLevelStatisticsDto getAcademicLevelStatistics() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request");
        }

        log.debug("Getting academic level statistics for tenant: {}", tenantId);

        Long totalAcademicLevels = academicLevelRepository.countByTenantId(tenantId);
        Long activeAcademicLevels = academicLevelRepository.countByTenantIdAndIsActiveTrue(tenantId);
        Long inactiveAcademicLevels = totalAcademicLevels - activeAcademicLevels;

        Map<String, Long> levelsByStatus = new HashMap<>();
        levelsByStatus.put("active", activeAcademicLevels);
        levelsByStatus.put("inactive", inactiveAcademicLevels);

        Map<Integer, Long> gradeOrderDistribution = academicLevelRepository
                .findGradeOrderDistributionByTenantId(tenantId)
                .stream()
                .collect(Collectors.toMap(
                    result -> (Integer) result[0],
                    result -> (Long) result[1]
                ));

        List<AcademicLevelStatisticsDto.AcademicLevelGradeCountDto> topLevelsByGrades = 
                academicLevelRepository.findTopLevelsByTenantId(tenantId, 5)
                .stream()
                .map(level -> AcademicLevelStatisticsDto.AcademicLevelGradeCountDto.builder()
                        .academicLevelId(level.getId().toString())
                        .academicLevelName(level.getName())
                        .academicLevelCode(level.getCode())
                        .gradeCount(0L) // TODO: Get actual grade count
                        .gradeOrder(level.getLevelOrder())
                        .build())
                .collect(Collectors.toList());

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        Long levelsCreatedLast30Days = academicLevelRepository.countByTenantIdAndCreatedAtAfter(tenantId, thirtyDaysAgo);
        Long levelsUpdatedLast30Days = academicLevelRepository.countByTenantIdAndUpdatedAtAfter(tenantId, thirtyDaysAgo);

        AcademicLevelStatisticsDto.RecentActivityDto recentActivity = AcademicLevelStatisticsDto.RecentActivityDto.builder()
                .levelsCreatedLast30Days(levelsCreatedLast30Days)
                .levelsUpdatedLast30Days(levelsUpdatedLast30Days)
                .levelsDeactivatedLast30Days(0L) // TODO: Implement if needed
                .recentlyModifiedLevels(List.of()) // TODO: Implement if needed
                .build();

        return AcademicLevelStatisticsDto.builder()
                .totalAcademicLevels(totalAcademicLevels)
                .activeAcademicLevels(activeAcademicLevels)
                .inactiveAcademicLevels(inactiveAcademicLevels)
                .averageGradesPerLevel(0.0) // TODO: Calculate actual average
                .levelsByStatus(levelsByStatus)
                .levelsByAgeRange(new HashMap<>()) // TODO: Implement if age ranges are used
                .topLevelsByGrades(topLevelsByGrades)
                .levelsWithNoGrades(List.of()) // TODO: Implement
                .gradeOrderDistribution(gradeOrderDistribution)
                .recentActivity(recentActivity)
                .build();
    }

    /**
     * Validates constraints before deletion
     * 
     * @param academicLevel Academic level to validate
     * @throws AcademicLevelHasDependenciesException if has dependencies
     */
    private void validateConstraints(AcademicLevel academicLevel) {
        Long gradeCount = academicLevelRepository.countAcademicGradesByLevelId(academicLevel.getId());
        if (gradeCount > 0) {
            throw new AcademicLevelHasDependenciesException(
                academicLevel.getId(), "academic grades", gradeCount);
        }

        Long studentCount = academicLevelRepository.countStudentsByLevelId(academicLevel.getId());
        if (studentCount > 0) {
            throw new AcademicLevelHasDependenciesException(
                academicLevel.getId(), "students", studentCount);
        }

    }

    /**
     * Validates the update DTO
     * 
     * @param updateDto DTO to validate
     * @param tenantId Tenant ID
     * @param excludeId ID to exclude from duplicate checks
     * @throws DuplicateAcademicLevelException if duplicate code or grade order
     */
    private void validateUpdateDto(AcademicLevelUpdateDto updateDto, UUID tenantId, UUID excludeId) {
        if (updateDto.getCode() != null) {
            if (academicLevelRepository.existsByCodeAndTenantIdAndIdNot(
                    updateDto.getCode(), tenantId, excludeId)) {
                throw new DuplicateAcademicLevelException(updateDto.getCode(), tenantId);
            }
        }

        if (updateDto.getGradeOrder() != null) {
            if (academicLevelRepository.existsByLevelOrderAndTenantIdAndIdNot(
                    updateDto.getGradeOrder(), tenantId, excludeId)) {
                throw new DuplicateAcademicLevelException(updateDto.getGradeOrder(), tenantId);
            }
        }

        if (!updateDto.isValidAgeRange()) {
            throw new BusinessException("Minimum age cannot be greater than maximum age");
        }
    }

    /**
     * Updates academic level fields from DTO
     * 
     * @param academicLevel Academic level to update
     * @param updateDto DTO containing update data
     */
    private void updateAcademicLevelFields(AcademicLevel academicLevel, AcademicLevelUpdateDto updateDto) {
        if (updateDto.getCode() != null) {
            academicLevel.setCode(updateDto.getCode().toUpperCase());
        }
        if (updateDto.getName() != null) {
            academicLevel.setName(updateDto.getName());
        }
        if (updateDto.getDescription() != null) {
            academicLevel.setDescription(updateDto.getDescription());
        }
        if (updateDto.getGradeOrder() != null) {
            academicLevel.setLevelOrder(updateDto.getGradeOrder());
        }
        if (updateDto.getIsActive() != null) {
            academicLevel.setIsActive(updateDto.getIsActive());
        }
    }

    /**
     * Gets the form schema for academic level creation
     * 
     * @return Form schema object
     */
    public Object getFormSchema() {
        return Map.of(
            "fields", List.of(
                Map.of(
                    "name", "campusId",
                    "label", "Campus",
                    "type", "select",
                    "required", true,
                    "placeholder", "Seleccione un campus"
                ),
                Map.of(
                    "name", "name",
                    "label", "Nombre del Nivel",
                    "type", "text",
                    "required", true,
                    "placeholder", "Ej: Primaria, Secundaria, Preescolar"
                ),
                Map.of(
                    "name", "description",
                    "label", "Descripción",
                    "type", "textarea",
                    "required", false,
                    "placeholder", "Descripción opcional del nivel académico"
                ),
                Map.of(
                    "name", "code",
                    "label", "Código",
                    "type", "text",
                    "required", true,
                    "placeholder", "Ej: PRIM, SEC, PRE"
                ),
                Map.of(
                    "name", "levelOrder",
                    "label", "Orden del Nivel",
                    "type", "number",
                    "required", false,
                    "placeholder", "Orden de aparición (se auto-asigna si no se especifica)"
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
                )
            ),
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
                "levelOrder", Map.of(
                    "min", 1,
                    "type", "number"
                )
            )
        );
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
    private void validateCreateDto(AcademicLevelCreateDto createDto, UUID tenantId) {
        if (!createDto.isValid()) {
            throw new BusinessException("Los datos del nivel académico no son válidos");
        }
        if (academicLevelRepository.existsByCodeAndCampusIdAndTenantId(
                createDto.getSanitizedCode(), createDto.getCampusId(), tenantId)) {
            throw new BusinessException("Ya existe un nivel académico con el código: " + createDto.getSanitizedCode());
        }
        if (createDto.getLevelOrder() != null && 
            academicLevelRepository.existsByLevelOrderAndCampusIdAndTenantId(
                createDto.getLevelOrder(), createDto.getCampusId(), tenantId)) {
            throw new BusinessException("Ya existe un nivel académico con el orden: " + createDto.getLevelOrder());
        }
    }

    /**
     * Maps an AcademicLevel entity to AcademicLevelResponseDto
     * 
     * @param academicLevel Entity to map
     * @return Response DTO
     */
    private AcademicLevelResponseDto mapToResponseDto(AcademicLevel academicLevel) {
        return AcademicLevelResponseDto.builder()
                .id(academicLevel.getId())
                .tenantId(academicLevel.getTenantId())
                .campusId(academicLevel.getCampusId())
                .name(academicLevel.getName())
                .description(academicLevel.getDescription())
                .code(academicLevel.getCode())
                .levelOrder(academicLevel.getLevelOrder())
                .status(academicLevel.getStatus())
                .isActive(academicLevel.getIsActive())
                .createdAt(academicLevel.getCreatedAt())
                .updatedAt(academicLevel.getUpdatedAt())
                .createdBy(academicLevel.getCreatedBy())
                .updatedBy(academicLevel.getUpdatedBy())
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
}
