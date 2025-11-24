package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.dict.CertificationLevelDictCreateDto;
import com.nexuscore.academic.dto.dict.CertificationLevelDictResponseDto;
import com.nexuscore.academic.dto.dict.CertificationLevelDictUpdateDto;
import com.nexuscore.academic.model.CertificationLevelDict;
import com.nexuscore.academic.repository.CertificationLevelDictRepository;
import com.nexuscore.academic.repository.ProgramTypeDictRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing certification level dictionary entries.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CertificationLevelDictService {

    private final CertificationLevelDictRepository repository;
    private final ProgramTypeDictRepository programTypeRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new certification level dictionary entry
     */
    public CertificationLevelDictResponseDto create(CertificationLevelDictCreateDto request) {
        log.info("Creating certification level: {} for program type: {}", request.getCode(), request.getProgramTypeId());
        
        try {
            // Validate program type exists
            if (!programTypeRepository.existsById(request.getProgramTypeId())) {
                log.warn("Program type not found with ID: {}", request.getProgramTypeId());
                throw new ResourceNotFoundException("ProgramTypeDict", request.getProgramTypeId().toString(), ErrorCode.PROGRAM_TYPE_002);
            }

            // Validate code uniqueness for the program type
            if (repository.existsByCodeAndProgramTypeId(request.getSanitizedCode(), request.getProgramTypeId())) {
                log.warn("Certification level with code '{}' already exists for program type: {}", 
                        request.getSanitizedCode(), request.getProgramTypeId());
                throw new BusinessException(
                    "Ya existe un nivel de certificación con el código: " + request.getSanitizedCode() + 
                    " para este tipo de programa",
                    ErrorCode.CERTIFICATION_LEVEL_001
                );
            }

            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = null;
            if (currentUserId != null) {
                user = userRepository.findById(currentUserId).orElse(null);
            }

            CertificationLevelDict entity = CertificationLevelDict.builder()
                    .code(request.getSanitizedCode())
                    .name(request.getSanitizedName())
                    .description(request.getSanitizedDescription())
                    .programTypeId(request.getProgramTypeId())
                    .isActive(true)
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            CertificationLevelDict saved = repository.save(entity);
            log.info("Certification level created successfully: {}", saved.getId());
            return mapToResponseDto(saved);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error creating certification level: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear el nivel de certificación: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all active certification levels
     */
    @Transactional(readOnly = true)
    public List<CertificationLevelDictResponseDto> findAll() {
        try {
            return repository.findAllActive().stream()
                    .map(this::mapToResponseDto)
                    .toList();
        } catch (Exception e) {
            log.error("Error listing certification levels: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar los niveles de certificación: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all certification levels for a specific program type
     */
    @Transactional(readOnly = true)
    public List<CertificationLevelDictResponseDto> findByProgramTypeId(UUID programTypeId) {
        try {
            return repository.findByProgramTypeIdAndDeletedAtIsNullOrderByNameAsc(programTypeId).stream()
                    .map(this::mapToResponseDto)
                    .toList();
        } catch (Exception e) {
            log.error("Error listing certification levels for program type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar los niveles de certificación: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a certification level by ID
     */
    @Transactional(readOnly = true)
    public CertificationLevelDictResponseDto findById(UUID id) {
        CertificationLevelDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Certification level not found with ID: {}", id);
                    return new ResourceNotFoundException("CertificationLevelDict", id.toString(), ErrorCode.CERTIFICATION_LEVEL_002);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Finds a certification level by code and program type
     */
    @Transactional(readOnly = true)
    public CertificationLevelDictResponseDto findByCodeAndProgramTypeId(String code, UUID programTypeId) {
        CertificationLevelDict entity = repository.findByCodeAndProgramTypeId(code, programTypeId)
                .orElseThrow(() -> {
                    log.warn("Certification level not found with code: {} for program type: {}", code, programTypeId);
                    return new ResourceNotFoundException("CertificationLevelDict", code, ErrorCode.CERTIFICATION_LEVEL_002);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Updates a certification level dictionary entry
     */
    public CertificationLevelDictResponseDto update(UUID id, CertificationLevelDictUpdateDto request) {
        log.info("Updating certification level: {}", id);
        
        CertificationLevelDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Certification level not found with ID: {}", id);
                    return new ResourceNotFoundException("CertificationLevelDict", id.toString(), ErrorCode.CERTIFICATION_LEVEL_002);
                });

        try {
            // Validate program type exists if being updated
            if (request.getProgramTypeId() != null && !programTypeRepository.existsById(request.getProgramTypeId())) {
                log.warn("Program type not found with ID: {}", request.getProgramTypeId());
                throw new ResourceNotFoundException("ProgramTypeDict", request.getProgramTypeId().toString(), ErrorCode.PROGRAM_TYPE_002);
            }

            // Validate code uniqueness if code or program type is being updated
            if (request.getCode() != null || request.getProgramTypeId() != null) {
                String code = request.getCode() != null ? request.getSanitizedCode() : entity.getCode();
                UUID newProgramTypeId = request.getProgramTypeId() != null ? request.getProgramTypeId() : entity.getProgramTypeId();
                
                if (!code.equals(entity.getCode()) || !newProgramTypeId.equals(entity.getProgramTypeId())) {
                    if (repository.existsByCodeAndProgramTypeIdAndIdNot(code, newProgramTypeId, id)) {
                        log.warn("Certification level with code '{}' already exists for program type: {}", code, newProgramTypeId);
                        throw new BusinessException(
                            "Ya existe un nivel de certificación con el código: " + code + " para este tipo de programa",
                            ErrorCode.CERTIFICATION_LEVEL_001
                        );
                    }
                }
            }

            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = null;
            if (currentUserId != null) {
                user = userRepository.findById(currentUserId).orElse(null);
            }

            if (request.getCode() != null) {
                entity.setCode(request.getSanitizedCode());
            }
            if (request.getName() != null) {
                entity.setName(request.getSanitizedName());
            }
            if (request.getDescription() != null) {
                entity.setDescription(request.getSanitizedDescription());
            }
            if (request.getProgramTypeId() != null) {
                entity.setProgramTypeId(request.getProgramTypeId());
            }
            if (request.getIsActive() != null) {
                entity.setIsActive(request.getIsActive());
            }

            entity.setUpdatedAt(OffsetDateTime.now());
            entity.setUpdatedBy(user);

            CertificationLevelDict updated = repository.save(entity);
            log.info("Certification level updated successfully: {}", updated.getId());
            return mapToResponseDto(updated);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error updating certification level: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar el nivel de certificación: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a certification level dictionary entry (soft delete)
     */
    public CertificationLevelDictResponseDto delete(UUID id) {
        log.info("Deleting certification level: {}", id);
        
        CertificationLevelDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Certification level not found with ID: {}", id);
                    return new ResourceNotFoundException("CertificationLevelDict", id.toString(), ErrorCode.CERTIFICATION_LEVEL_002);
                });

        try {
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = null;
            if (currentUserId != null) {
                user = userRepository.findById(currentUserId).orElse(null);
            }

            entity.setDeletedAt(OffsetDateTime.now());
            entity.setDeletedBy(user);
            entity.setIsActive(false);

            CertificationLevelDict deleted = repository.save(entity);
            log.info("Certification level deleted successfully: {}", deleted.getId());
            return mapToResponseDto(deleted);
        } catch (Exception e) {
            log.error("Error deleting certification level: {}", e.getMessage(), e);
            throw new RuntimeException("Error al eliminar el nivel de certificación: " + e.getMessage(), e);
        }
    }

    /**
     * Maps CertificationLevelDict entity to CertificationLevelDictResponseDto
     */
    private CertificationLevelDictResponseDto mapToResponseDto(CertificationLevelDict entity) {
        CertificationLevelDictResponseDto.CertificationLevelDictResponseDtoBuilder builder = CertificationLevelDictResponseDto.builder()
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
            com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto programTypeDto = 
                com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto.builder()
                    .id(entity.getProgramType().getId())
                    .code(entity.getProgramType().getCode())
                    .name(entity.getProgramType().getName())
                    .description(entity.getProgramType().getDescription())
                    .isActive(entity.getProgramType().getIsActive())
                    .createdAt(entity.getProgramType().getCreatedAt())
                    .updatedAt(entity.getProgramType().getUpdatedAt())
                    .deletedAt(entity.getProgramType().getDeletedAt())
                    .build();
            builder.programType(programTypeDto);
        }

        return builder.build();
    }
}

