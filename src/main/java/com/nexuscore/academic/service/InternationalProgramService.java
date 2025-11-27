package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.international.InternationalProgramBatchCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramPublicDto;
import com.nexuscore.academic.dto.international.InternationalProgramResponseDto;
import com.nexuscore.academic.dto.international.InternationalProgramStatisticsDto;
import com.nexuscore.academic.dto.international.InternationalProgramUpdateDto;
import com.nexuscore.academic.model.CertificationLevelDict;
import com.nexuscore.academic.model.InternationalProgram;
import com.nexuscore.academic.model.ProgramTypeDict;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.academic.repository.CertificationLevelDictRepository;
import com.nexuscore.academic.repository.InternationalProgramRepository;
import com.nexuscore.academic.repository.ProgramTypeDictRepository;
import com.nexuscore.academic.specification.InternationalProgramSpecification;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing international programs.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InternationalProgramService {

    private final InternationalProgramRepository repository;
    private final CampusRepository campusRepository;
    private final ProgramTypeDictRepository programTypeRepository;
    private final CertificationLevelDictRepository certificationLevelRepository;

    /**
     * Creates a new international program
     */
    public InternationalProgramResponseDto createInternationalProgram(InternationalProgramCreateDto createDto) {
        log.info("Creating international program: {}", createDto.getProgramName());
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        validateCreateDto(createDto, tenantId);

        // Get next display order if not provided
        Integer displayOrder = createDto.getDisplayOrder();
        if (displayOrder == null && createDto.getCampusId() != null) {
            displayOrder = repository.findNextDisplayOrder(createDto.getCampusId(), tenantId);
            if (displayOrder == null) {
                displayOrder = 0;
            }
        } else if (displayOrder == null) {
            displayOrder = 0;
        }

        UUID currentUserId = getCurrentUserId();

        InternationalProgram program = InternationalProgram.builder()
                .tenantId(tenantId)
                .campusId(createDto.getCampusId())
                .programTypeId(createDto.getProgramTypeId())
                .programName(createDto.getSanitizedProgramName())
                .description(createDto.getSanitizedDescription())
                .certificationLevelId(createDto.getCertificationLevelId())
                .accreditationNumber(createDto.getSanitizedAccreditationNumber())
                .startDate(createDto.getStartDate())
                .isVisiblePublic(createDto.getIsVisiblePublic() != null ? createDto.getIsVisiblePublic() : false)
                .displayOrder(displayOrder)
                .logoUrl(createDto.getSanitizedLogoUrl())
                .websiteUrl(createDto.getSanitizedWebsiteUrl())
                .isActive(true)
                .createdBy(currentUserId)
                .updatedBy(currentUserId)
                .build();

        InternationalProgram saved = repository.save(program);
        log.info("International program created successfully: {}", saved.getId());

        return mapToResponseDto(saved);
    }

    /**
     * Finds all international programs with optional filters using JPA Specification.
     * All filters are optional and can be combined.
     *
     * @param pageable             Pagination and sorting parameters
     * @param campusId             Optional - Filter by campus
     * @param programTypeId        Optional - Filter by program type
     * @param certificationLevelId Optional - Filter by certification level
     * @param isActive             Optional - Filter by active status
     * @param isVisiblePublic      Optional - Filter by public visibility
     * @param programName          Optional - Partial search by program name
     * @return SimplePageResponse with filtered international programs
     */
    @Transactional(readOnly = true)
    public SimplePageResponse<InternationalProgramResponseDto> findAllInternationalPrograms(
            Pageable pageable,
            UUID campusId,
            UUID programTypeId,
            UUID certificationLevelId,
            Boolean isActive,
            Boolean isVisiblePublic,
            String programName) {
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        log.debug("Finding international programs for tenant: {}, campusId: {}, programTypeId: {}, " +
                "certificationLevelId: {}, isActive: {}, isVisiblePublic: {}, programName: {}", 
                tenantId, campusId, programTypeId, certificationLevelId, isActive, isVisiblePublic, programName);

        Specification<InternationalProgram> spec = InternationalProgramSpecification.filterBy(
                tenantId,
                campusId,
                programTypeId,
                certificationLevelId,
                isActive,
                isVisiblePublic,
                programName
        );

        Page<InternationalProgram> programs = repository.findAll(spec, pageable);

        return SimplePageResponse.<InternationalProgramResponseDto>builder()
                .content(programs.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .currentPage(programs.getNumber())
                .totalElements(programs.getTotalElements())
                .totalPages(programs.getTotalPages())
                .build();
    }

    /**
     * Finds an international program by ID
     */
    @Transactional(readOnly = true)
    public InternationalProgramResponseDto findInternationalProgramById(UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        InternationalProgram program = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("International program not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException(
                        "InternationalProgram", id.toString(), ErrorCode.INTERNATIONAL_PROGRAM_002
                    );
                });

        return mapToResponseDto(program);
    }

    /**
     * Updates an international program
     */
    public InternationalProgramResponseDto updateInternationalProgram(
            UUID id, InternationalProgramUpdateDto updateDto) {
        log.info("Updating international program: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        InternationalProgram program = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("International program not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException(
                        "InternationalProgram", id.toString(), ErrorCode.INTERNATIONAL_PROGRAM_002
                    );
                });

        validateUpdateDto(updateDto, tenantId, id);

        updateProgramFields(program, updateDto);
        program.setUpdatedAt(LocalDateTime.now());
        program.setUpdatedBy(getCurrentUserId());

        InternationalProgram saved = repository.save(program);
        log.info("International program updated successfully: {}", saved.getId());

        return mapToResponseDto(saved);
    }

    /**
     * Deletes an international program (soft delete)
     */
    public void deleteInternationalProgram(UUID id) {
        log.info("Deleting international program: {}", id);
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        InternationalProgram program = repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("International program not found with ID {} for tenant {}", id, tenantId);
                    return new ResourceNotFoundException(
                        "InternationalProgram", id.toString(), ErrorCode.INTERNATIONAL_PROGRAM_002
                    );
                });

        program.setIsActive(false);
        program.setDeletedAt(LocalDateTime.now());
        program.setUpdatedAt(LocalDateTime.now());
        program.setUpdatedBy(getCurrentUserId());

        repository.save(program);
        log.info("International program deleted successfully: {}", id);
    }


    /**
     * Batch creates multiple international programs for a campus
     */
    public List<InternationalProgramResponseDto> batchCreateInternationalPrograms(
            InternationalProgramBatchCreateDto batchDto) {
        log.info("Batch creating {} programs for campus: {}", 
                batchDto.getPrograms().size(), batchDto.getCampusId());
        
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        // Validate campus exists and belongs to tenant
        campusRepository.findByIdAndTenantId(batchDto.getCampusId(), tenantId)
                .orElseThrow(() -> {
                    log.warn("Campus not found with ID {} for tenant {}", batchDto.getCampusId(), tenantId);
                    return new ResourceNotFoundException(
                        "Campus", batchDto.getCampusId().toString(), ErrorCode.CAMPUS_002
                    );
                });

        List<InternationalProgramResponseDto> createdPrograms = new ArrayList<>();
        UUID currentUserId = getCurrentUserId();

        for (InternationalProgramCreateDto createDto : batchDto.getPrograms()) {
            // Set campus ID from batch DTO
            createDto.setCampusId(batchDto.getCampusId());
            
            validateCreateDto(createDto, tenantId);

            Integer displayOrder = createDto.getDisplayOrder();
            if (displayOrder == null) {
                displayOrder = repository.findNextDisplayOrder(batchDto.getCampusId(), tenantId);
                if (displayOrder == null) {
                    displayOrder = 0;
                }
            }

            InternationalProgram program = InternationalProgram.builder()
                    .tenantId(tenantId)
                    .campusId(batchDto.getCampusId())
                    .programTypeId(createDto.getProgramTypeId())
                    .programName(createDto.getSanitizedProgramName())
                    .description(createDto.getSanitizedDescription())
                    .certificationLevelId(createDto.getCertificationLevelId())
                    .accreditationNumber(createDto.getSanitizedAccreditationNumber())
                    .startDate(createDto.getStartDate())
                    .isVisiblePublic(createDto.getIsVisiblePublic() != null ? createDto.getIsVisiblePublic() : false)
                    .displayOrder(displayOrder)
                    .logoUrl(createDto.getSanitizedLogoUrl())
                    .websiteUrl(createDto.getSanitizedWebsiteUrl())
                    .isActive(true)
                    .createdBy(currentUserId)
                    .updatedBy(currentUserId)
                    .build();

            InternationalProgram saved = repository.save(program);
            createdPrograms.add(mapToResponseDto(saved));
        }

        log.info("Batch created {} programs successfully", createdPrograms.size());
        return createdPrograms;
    }

    /**
     * Gets statistics about international programs
     */
    @Transactional(readOnly = true)
    public InternationalProgramStatisticsDto getInternationalProgramStatistics() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(
                "No se pudo resolver el tenant desde la request",
                ErrorCode.VALIDATION_001
            );
        }

        log.debug("Getting international program statistics for tenant: {}", tenantId);

        Long totalPrograms = repository.count();
        Long campusesWithPrograms = repository.countCampusesWithPrograms(tenantId);

        List<Object[]> programsByType = repository.countByProgramTypeForTenant(tenantId);
        Map<String, Long> programsByTypeMap = new HashMap<>();
        List<InternationalProgramStatisticsDto.ProgramTypeCountDto> mostOfferedPrograms = new ArrayList<>();

        for (Object[] result : programsByType) {
            UUID programTypeId = (UUID) result[0];
            Long count = (Long) result[1];
            
            ProgramTypeDict programType = programTypeRepository.findById(programTypeId).orElse(null);
            if (programType != null) {
                programsByTypeMap.put(programType.getCode(), count);
                mostOfferedPrograms.add(InternationalProgramStatisticsDto.ProgramTypeCountDto.builder()
                        .programTypeCode(programType.getCode())
                        .programTypeName(programType.getName())
                        .count(count)
                        .build());
            }
        }

        // Sort by count descending
        mostOfferedPrograms.sort((a, b) -> Long.compare(b.getCount(), a.getCount()));

        return InternationalProgramStatisticsDto.builder()
                .totalPrograms(totalPrograms)
                .campusesWithPrograms(campusesWithPrograms)
                .programsByType(programsByTypeMap)
                .mostOfferedPrograms(mostOfferedPrograms)
                .build();
    }

    /**
     * Finds public programs for a campus (used by public API)
     * This version accepts tenantId as parameter for public API
     */
    @Transactional(readOnly = true)
    public List<InternationalProgramPublicDto> findPublicProgramsByCampus(UUID campusId, UUID tenantId) {
        log.debug("Finding public programs for campus: {} in tenant: {}", campusId, tenantId);

        List<InternationalProgram> programs = repository
                .findByCampusIdAndTenantIdAndIsVisiblePublicTrueAndIsActiveTrue(campusId, tenantId);

        return programs.stream()
                .map(this::mapToPublicDto)
                .collect(Collectors.toList());
    }

    // ==========================================
    // PRIVATE VALIDATION METHODS
    // ==========================================

    private void validateCreateDto(InternationalProgramCreateDto dto, UUID tenantId) {
        // Validate program type exists
        ProgramTypeDict programType = programTypeRepository.findById(dto.getProgramTypeId())
                .orElseThrow(() -> {
                    log.warn("Program type not found with ID: {}", dto.getProgramTypeId());
                    return new ResourceNotFoundException(
                        "ProgramTypeDict", dto.getProgramTypeId().toString(), ErrorCode.PROGRAM_TYPE_002
                    );
                });

        if (!Boolean.TRUE.equals(programType.getIsActive()) || programType.getDeletedAt() != null) {
            throw new BusinessException(
                "El tipo de programa no está activo",
                ErrorCode.PROGRAM_TYPE_002
            );
        }

        // Validate certification level exists and belongs to program type
        CertificationLevelDict certificationLevel = certificationLevelRepository
                .findById(dto.getCertificationLevelId())
                .orElseThrow(() -> {
                    log.warn("Certification level not found with ID: {}", dto.getCertificationLevelId());
                    return new ResourceNotFoundException(
                        "CertificationLevelDict", dto.getCertificationLevelId().toString(), 
                        ErrorCode.CERTIFICATION_LEVEL_002
                    );
                });

        if (!certificationLevel.getProgramTypeId().equals(dto.getProgramTypeId())) {
            log.warn("Certification level {} does not belong to program type {}", 
                    dto.getCertificationLevelId(), dto.getProgramTypeId());
            throw new BusinessException(
                "El nivel de certificación no pertenece al tipo de programa especificado",
                ErrorCode.CERTIFICATION_LEVEL_003
            );
        }

        if (!Boolean.TRUE.equals(certificationLevel.getIsActive()) || certificationLevel.getDeletedAt() != null) {
            throw new BusinessException(
                "El nivel de certificación no está activo",
                ErrorCode.CERTIFICATION_LEVEL_002
            );
        }

        // Validate campus belongs to tenant if provided
        if (dto.getCampusId() != null) {
            campusRepository.findByIdAndTenantId(dto.getCampusId(), tenantId)
                    .orElseThrow(() -> {
                        log.warn("Campus not found with ID {} for tenant {}", dto.getCampusId(), tenantId);
                        return new ResourceNotFoundException(
                            "Campus", dto.getCampusId().toString(), ErrorCode.INTERNATIONAL_PROGRAM_005
                        );
                    });
        }

        // Validate no duplicate program (same type and level for same campus)
        if (dto.getCampusId() != null) {
            if (repository.existsByCampusIdAndProgramTypeIdAndCertificationLevelIdAndTenantId(
                    dto.getCampusId(), dto.getProgramTypeId(), dto.getCertificationLevelId(), tenantId)) {
                log.warn("Duplicate program: campus {}, type {}, level {}", 
                        dto.getCampusId(), dto.getProgramTypeId(), dto.getCertificationLevelId());
                throw new BusinessException(
                    "Ya existe un programa internacional con el mismo tipo y nivel para este campus",
                    ErrorCode.INTERNATIONAL_PROGRAM_001
                );
            }
        }

        // Validate display order uniqueness if provided
        if (dto.getDisplayOrder() != null && dto.getCampusId() != null) {
            if (repository.existsByCampusIdAndDisplayOrderAndTenantId(
                    dto.getCampusId(), dto.getDisplayOrder(), tenantId)) {
                log.warn("Display order {} already in use for campus {}", 
                        dto.getDisplayOrder(), dto.getCampusId());
                throw new BusinessException(
                    "El orden de visualización ya está en uso para este campus",
                    ErrorCode.INTERNATIONAL_PROGRAM_004
                );
            }
        }

        // Validate start date (not more than 5 years in the future)
        if (dto.getStartDate() != null) {
            LocalDate maxDate = LocalDate.now().plusYears(5);
            if (dto.getStartDate().isAfter(maxDate)) {
                throw new BusinessException(
                    "La fecha de inicio no puede ser mayor a 5 años en el futuro",
                    ErrorCode.VALIDATION_001
                );
            }
        }

        // Validate required fields if publicly visible
        if (Boolean.TRUE.equals(dto.getIsVisiblePublic())) {
            if (!dto.isValidForPublicDisplay()) {
                throw new BusinessException(
                    "Todos los campos obligatorios deben estar completos si el programa es visible públicamente",
                    ErrorCode.VALIDATION_001
                );
            }
        }
    }

    private void validateUpdateDto(InternationalProgramUpdateDto dto, UUID tenantId, UUID programId) {
        // Validate program type if being updated
        if (dto.getProgramTypeId() != null) {
            ProgramTypeDict programType = programTypeRepository.findById(dto.getProgramTypeId())
                    .orElseThrow(() -> {
                        log.warn("Program type not found with ID: {}", dto.getProgramTypeId());
                        return new ResourceNotFoundException(
                            "ProgramTypeDict", dto.getProgramTypeId().toString(), ErrorCode.PROGRAM_TYPE_002
                        );
                    });

            if (!Boolean.TRUE.equals(programType.getIsActive()) || programType.getDeletedAt() != null) {
                throw new BusinessException(
                    "El tipo de programa no está activo",
                    ErrorCode.PROGRAM_TYPE_002
                );
            }
        }

        // Validate certification level if being updated
        if (dto.getCertificationLevelId() != null) {
            CertificationLevelDict certificationLevel = certificationLevelRepository
                    .findById(dto.getCertificationLevelId())
                    .orElseThrow(() -> {
                        log.warn("Certification level not found with ID: {}", dto.getCertificationLevelId());
                        return new ResourceNotFoundException(
                            "CertificationLevelDict", dto.getCertificationLevelId().toString(), 
                            ErrorCode.CERTIFICATION_LEVEL_002
                        );
                    });

            UUID programTypeId = dto.getProgramTypeId() != null ? 
                    dto.getProgramTypeId() : 
                    repository.findById(programId).map(InternationalProgram::getProgramTypeId).orElse(null);

            if (programTypeId != null && !certificationLevel.getProgramTypeId().equals(programTypeId)) {
                throw new BusinessException(
                    "El nivel de certificación no pertenece al tipo de programa especificado",
                    ErrorCode.CERTIFICATION_LEVEL_003
                );
            }

            if (!Boolean.TRUE.equals(certificationLevel.getIsActive()) || certificationLevel.getDeletedAt() != null) {
                throw new BusinessException(
                    "El nivel de certificación no está activo",
                    ErrorCode.CERTIFICATION_LEVEL_002
                );
            }
        }

        // Validate campus if being updated
        if (dto.getCampusId() != null) {
            campusRepository.findByIdAndTenantId(dto.getCampusId(), tenantId)
                    .orElseThrow(() -> {
                        log.warn("Campus not found with ID {} for tenant {}", dto.getCampusId(), tenantId);
                        return new ResourceNotFoundException(
                            "Campus", dto.getCampusId().toString(), ErrorCode.INTERNATIONAL_PROGRAM_005
                        );
                    });
        }

        // Validate no duplicate if type/level/campus is being updated
        InternationalProgram existing = repository.findById(programId).orElse(null);
        if (existing != null) {
            UUID campusId = dto.getCampusId() != null ? dto.getCampusId() : existing.getCampusId();
            UUID programTypeId = dto.getProgramTypeId() != null ? dto.getProgramTypeId() : existing.getProgramTypeId();
            UUID certificationLevelId = dto.getCertificationLevelId() != null ? 
                    dto.getCertificationLevelId() : existing.getCertificationLevelId();

            if (campusId != null && programTypeId != null && certificationLevelId != null) {
                if (repository.existsByCampusIdAndProgramTypeIdAndCertificationLevelIdAndTenantIdAndIdNot(
                        campusId, programTypeId, certificationLevelId, tenantId, programId)) {
                    throw new BusinessException(
                        "Ya existe un programa internacional con el mismo tipo y nivel para este campus",
                        ErrorCode.INTERNATIONAL_PROGRAM_001
                    );
                }
            }
        }

        // Validate display order uniqueness if being updated
        if (dto.getDisplayOrder() != null) {
            UUID campusId = dto.getCampusId() != null ? 
                    dto.getCampusId() : 
                    (existing != null ? existing.getCampusId() : null);

            if (campusId != null) {
                if (repository.existsByCampusIdAndDisplayOrderAndTenantIdAndIdNot(
                        campusId, dto.getDisplayOrder(), tenantId, programId)) {
                    throw new BusinessException(
                        "El orden de visualización ya está en uso para este campus",
                        ErrorCode.INTERNATIONAL_PROGRAM_004
                    );
                }
            }
        }

        // Validate start date
        if (dto.getStartDate() != null) {
            LocalDate maxDate = LocalDate.now().plusYears(5);
            if (dto.getStartDate().isAfter(maxDate)) {
                throw new BusinessException(
                    "La fecha de inicio no puede ser mayor a 5 años en el futuro",
                    ErrorCode.VALIDATION_001
                );
            }
        }
    }

    // ==========================================
    // PRIVATE HELPER METHODS
    // ==========================================

    private void updateProgramFields(InternationalProgram program, InternationalProgramUpdateDto dto) {
        if (dto.getCampusId() != null) {
            program.setCampusId(dto.getCampusId());
        }
        if (dto.getProgramTypeId() != null) {
            program.setProgramTypeId(dto.getProgramTypeId());
        }
        if (dto.getProgramName() != null) {
            program.setProgramName(dto.getSanitizedProgramName());
        }
        if (dto.getDescription() != null) {
            program.setDescription(dto.getSanitizedDescription());
        }
        if (dto.getCertificationLevelId() != null) {
            program.setCertificationLevelId(dto.getCertificationLevelId());
        }
        if (dto.getAccreditationNumber() != null) {
            program.setAccreditationNumber(dto.getSanitizedAccreditationNumber());
        }
        if (dto.getStartDate() != null) {
            program.setStartDate(dto.getStartDate());
        }
        if (dto.getIsVisiblePublic() != null) {
            program.setIsVisiblePublic(dto.getIsVisiblePublic());
        }
        if (dto.getDisplayOrder() != null) {
            program.setDisplayOrder(dto.getDisplayOrder());
        }
        if (dto.getLogoUrl() != null) {
            program.setLogoUrl(dto.getSanitizedLogoUrl());
        }
        if (dto.getWebsiteUrl() != null) {
            program.setWebsiteUrl(dto.getSanitizedWebsiteUrl());
        }
        if (dto.getIsActive() != null) {
            program.setIsActive(dto.getIsActive());
        }
    }

    private UUID getCurrentUserId() {
        try {
            return com.nexuscore.common.util.SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            log.warn("Could not get current user ID: {}", e.getMessage());
            return null;
        }
    }

    // ==========================================
    // PRIVATE MAPPER METHODS
    // ==========================================

    private InternationalProgramResponseDto mapToResponseDto(InternationalProgram entity) {
        InternationalProgramResponseDto.InternationalProgramResponseDtoBuilder builder = 
                InternationalProgramResponseDto.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .campusId(entity.getCampusId())
                .programTypeId(entity.getProgramTypeId())
                .programName(entity.getProgramName())
                .description(entity.getDescription())
                .certificationLevelId(entity.getCertificationLevelId())
                .accreditationNumber(entity.getAccreditationNumber())
                .startDate(entity.getStartDate())
                .isVisiblePublic(entity.getIsVisiblePublic())
                .displayOrder(entity.getDisplayOrder())
                .logoUrl(entity.getLogoUrl())
                .websiteUrl(entity.getWebsiteUrl())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy());

        // Load program type if available
        if (entity.getProgramType() != null) {
            builder.programType(mapProgramTypeToDto(entity.getProgramType()));
        } else if (entity.getProgramTypeId() != null) {
            programTypeRepository.findById(entity.getProgramTypeId())
                    .ifPresent(pt -> builder.programType(mapProgramTypeToDto(pt)));
        }

        // Load certification level if available
        if (entity.getCertificationLevel() != null) {
            builder.certificationLevel(mapCertificationLevelToDto(entity.getCertificationLevel()));
        } else if (entity.getCertificationLevelId() != null) {
            certificationLevelRepository.findById(entity.getCertificationLevelId())
                    .ifPresent(cl -> builder.certificationLevel(mapCertificationLevelToDto(cl)));
        }

        return builder.build();
    }

    private InternationalProgramPublicDto mapToPublicDto(InternationalProgram entity) {
        InternationalProgramPublicDto.InternationalProgramPublicDtoBuilder builder = 
                InternationalProgramPublicDto.builder()
                .id(entity.getId())
                .programName(entity.getProgramName())
                .description(entity.getDescription())
                .logoUrl(entity.getLogoUrl())
                .websiteUrl(entity.getWebsiteUrl())
                .startDate(entity.getStartDate());

        // Load program type info
        if (entity.getProgramType() != null) {
            builder.programTypeCode(entity.getProgramType().getCode())
                   .programTypeName(entity.getProgramType().getName());
        } else if (entity.getProgramTypeId() != null) {
            programTypeRepository.findById(entity.getProgramTypeId())
                    .ifPresent(pt -> {
                        builder.programTypeCode(pt.getCode())
                               .programTypeName(pt.getName());
                    });
        }

        // Load certification level info
        if (entity.getCertificationLevel() != null) {
            builder.certificationLevelCode(entity.getCertificationLevel().getCode())
                   .certificationLevelName(entity.getCertificationLevel().getName());
        } else if (entity.getCertificationLevelId() != null) {
            certificationLevelRepository.findById(entity.getCertificationLevelId())
                    .ifPresent(cl -> {
                        builder.certificationLevelCode(cl.getCode())
                               .certificationLevelName(cl.getName());
                    });
        }

        return builder.build();
    }

    private com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto mapProgramTypeToDto(ProgramTypeDict entity) {
        return com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }

    private com.nexuscore.academic.dto.dict.CertificationLevelDictResponseDto mapCertificationLevelToDto(
            CertificationLevelDict entity) {
        com.nexuscore.academic.dto.dict.CertificationLevelDictResponseDto.CertificationLevelDictResponseDtoBuilder builder = 
                com.nexuscore.academic.dto.dict.CertificationLevelDictResponseDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .programTypeId(entity.getProgramTypeId())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt());

        // Load program type if available
        if (entity.getProgramType() != null) {
            builder.programType(mapProgramTypeToDto(entity.getProgramType()));
        }

        return builder.build();
    }
}

