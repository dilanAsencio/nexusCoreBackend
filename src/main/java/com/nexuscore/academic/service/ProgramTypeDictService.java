package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.dict.ProgramTypeDictCreateDto;
import com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto;
import com.nexuscore.academic.dto.dict.ProgramTypeDictUpdateDto;
import com.nexuscore.academic.model.ProgramTypeDict;
import com.nexuscore.academic.repository.ProgramTypeDictRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.util.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing program type dictionary entries.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProgramTypeDictService {

    private final ProgramTypeDictRepository repository;
    private final UserRepository userRepository;

    /**
     * Creates a new program type dictionary entry
     */
    public ProgramTypeDictResponseDto create(ProgramTypeDictCreateDto request) {
        log.info("Creating program type: {}", request.getCode());
        
        try {
            // Validate code uniqueness
            if (repository.existsByCode(request.getSanitizedCode())) {
                log.warn("Program type with code '{}' already exists", request.getSanitizedCode());
                throw new BusinessException(
                    "Ya existe un tipo de programa con el código: " + request.getSanitizedCode(),
                    ErrorCode.PROGRAM_TYPE_001
                );
            }

            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = null;
            if (currentUserId != null) {
                user = userRepository.findById(currentUserId).orElse(null);
            }

            ProgramTypeDict entity = ProgramTypeDict.builder()
                    .code(request.getSanitizedCode())
                    .name(request.getSanitizedName())
                    .description(request.getSanitizedDescription())
                    .isActive(true)
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            ProgramTypeDict saved = repository.save(entity);
            log.info("Program type created successfully: {}", saved.getId());
            return mapToResponseDto(saved);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error creating program type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear el tipo de programa: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all active program types
     */
    @Transactional(readOnly = true)
    public List<ProgramTypeDictResponseDto> findAll() {
        try {
            return repository.findAllActive().stream()
                    .map(this::mapToResponseDto)
                    .toList();
        } catch (Exception e) {
            log.error("Error listing program types: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar los tipos de programa: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a program type by ID
     */
    @Transactional(readOnly = true)
    public ProgramTypeDictResponseDto findById(UUID id) {
        ProgramTypeDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Program type not found with ID: {}", id);
                    return new ResourceNotFoundException("ProgramTypeDict", id.toString(), ErrorCode.PROGRAM_TYPE_002);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Finds a program type by code
     */
    @Transactional(readOnly = true)
    public ProgramTypeDictResponseDto findByCode(String code) {
        ProgramTypeDict entity = repository.findByCode(code)
                .orElseThrow(() -> {
                    log.warn("Program type not found with code: {}", code);
                    return new ResourceNotFoundException("ProgramTypeDict", code, ErrorCode.PROGRAM_TYPE_002);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Updates a program type dictionary entry
     */
    public ProgramTypeDictResponseDto update(UUID id, ProgramTypeDictUpdateDto request) {
        log.info("Updating program type: {}", id);
        
        ProgramTypeDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Program type not found with ID: {}", id);
                    return new ResourceNotFoundException("ProgramTypeDict", id.toString(), ErrorCode.PROGRAM_TYPE_002);
                });

        try {
            // Validate code uniqueness if code is being updated
            if (request.getCode() != null && !request.getSanitizedCode().equals(entity.getCode())) {
                if (repository.existsByCodeAndIdNot(request.getSanitizedCode(), id)) {
                    log.warn("Program type with code '{}' already exists", request.getSanitizedCode());
                    throw new BusinessException(
                        "Ya existe un tipo de programa con el código: " + request.getSanitizedCode(),
                        ErrorCode.PROGRAM_TYPE_001
                    );
                }
                entity.setCode(request.getSanitizedCode());
            }

            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = null;
            if (currentUserId != null) {
                user = userRepository.findById(currentUserId).orElse(null);
            }

            if (request.getName() != null) {
                entity.setName(request.getSanitizedName());
            }
            if (request.getDescription() != null) {
                entity.setDescription(request.getSanitizedDescription());
            }
            if (request.getIsActive() != null) {
                entity.setIsActive(request.getIsActive());
            }

            entity.setUpdatedAt(OffsetDateTime.now());
            entity.setUpdatedBy(user);

            ProgramTypeDict updated = repository.save(entity);
            log.info("Program type updated successfully: {}", updated.getId());
            return mapToResponseDto(updated);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error updating program type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar el tipo de programa: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a program type dictionary entry (soft delete)
     */
    public ProgramTypeDictResponseDto delete(UUID id) {
        log.info("Deleting program type: {}", id);
        
        ProgramTypeDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Program type not found with ID: {}", id);
                    return new ResourceNotFoundException("ProgramTypeDict", id.toString(), ErrorCode.PROGRAM_TYPE_002);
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

            ProgramTypeDict deleted = repository.save(entity);
            log.info("Program type deleted successfully: {}", deleted.getId());
            return mapToResponseDto(deleted);
        } catch (Exception e) {
            log.error("Error deleting program type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al eliminar el tipo de programa: " + e.getMessage(), e);
        }
    }

    /**
     * Maps ProgramTypeDict entity to ProgramTypeDictResponseDto
     */
    private ProgramTypeDictResponseDto mapToResponseDto(ProgramTypeDict entity) {
        return ProgramTypeDictResponseDto.builder()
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
}

