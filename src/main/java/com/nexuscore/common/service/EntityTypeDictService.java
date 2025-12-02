package com.nexuscore.common.service;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.dto.dict.EntityTypeDictCreateDto;
import com.nexuscore.common.dto.dict.EntityTypeDictResponseDto;
import com.nexuscore.common.dto.dict.EntityTypeDictUpdateDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.EntityTypeDict;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.EntityTypeDictRepository;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing entity type dictionary entries.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EntityTypeDictService {

    private final EntityTypeDictRepository repository;
    private final StatusRepository statusRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new entity type dictionary entry
     */
    public EntityTypeDictResponseDto create(EntityTypeDictCreateDto request) {
        log.info("Creating entity type: {}", request.getCode());
        
        try {
            // Validate code uniqueness
            if (repository.existsByCode(request.getSanitizedCode())) {
                log.warn("Entity type with code '{}' already exists", request.getSanitizedCode());
                throw new BusinessException(
                    "Ya existe un tipo de entidad con el código: " + request.getSanitizedCode(),
                    ErrorCode.NOT_FOUND
                );
            }

            // Validate status exists and is active
            StatusEntity status = statusRepository.findById(request.getStatusId())
                    .orElseThrow(() -> {
                        log.warn("Status not found with ID: {}", request.getStatusId());
                        return new ResourceNotFoundException("StatusEntity", request.getStatusId().toString(), ErrorCode.NOT_FOUND);
                    });
            
            if (status.getDeletedAt() != null) {
                log.warn("Status with ID '{}' is deleted", request.getStatusId());
                throw new BusinessException(
                    "El estado especificado no está activo",
                    ErrorCode.NOT_FOUND
                );
            }

            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = null;
            if (currentUserId != null) {
                user = userRepository.findById(currentUserId).orElse(null);
            }

            EntityTypeDict entity = EntityTypeDict.builder()
                    .code(request.getSanitizedCode())
                    .name(request.getSanitizedName())
                    .description(request.getSanitizedDescription())
                    .statusId(request.getStatusId())
                    .isActive(true)
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            EntityTypeDict saved = repository.save(entity);
            log.info("Entity type created successfully: {}", saved.getId());
            return mapToResponseDto(saved);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error creating entity type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear el tipo de entidad: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all active entity types
     */
    @Transactional(readOnly = true)
    public List<EntityTypeDictResponseDto> findAll() {
        try {
            return repository.findAllActive().stream()
                    .map(this::mapToResponseDto)
                    .toList();
        } catch (Exception e) {
            log.error("Error listing entity types: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar los tipos de entidad: " + e.getMessage(), e);
        }
    }

    /**
     * Finds an entity type by ID
     */
    @Transactional(readOnly = true)
    public EntityTypeDictResponseDto findById(UUID id) {
        EntityTypeDict entity = repository.findByIdAndActive(id)
                .orElseThrow(() -> {
                    log.warn("Entity type not found with ID: {}", id);
                    return new ResourceNotFoundException("EntityTypeDict", id.toString(), ErrorCode.NOT_FOUND);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Finds an entity type by code
     */
    @Transactional(readOnly = true)
    public EntityTypeDictResponseDto findByCode(String code) {
        EntityTypeDict entity = repository.findByCodeAndActive(code)
                .orElseThrow(() -> {
                    log.warn("Entity type not found with code: {}", code);
                    return new ResourceNotFoundException("EntityTypeDict", code, ErrorCode.NOT_FOUND);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Updates an entity type dictionary entry
     */
    public EntityTypeDictResponseDto update(UUID id, EntityTypeDictUpdateDto request) {
        log.info("Updating entity type: {}", id);
        
        EntityTypeDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Entity type not found with ID: {}", id);
                    return new ResourceNotFoundException("EntityTypeDict", id.toString(), ErrorCode.NOT_FOUND);
                });

        try {
            // Validate code uniqueness if code is being updated
            if (request.getCode() != null && !request.getSanitizedCode().equals(entity.getCode())) {
                if (repository.existsByCodeAndIdNot(request.getSanitizedCode(), id)) {
                    log.warn("Entity type with code '{}' already exists", request.getSanitizedCode());
                    throw new BusinessException(
                        "Ya existe un tipo de entidad con el código: " + request.getSanitizedCode(),
                        ErrorCode.NOT_FOUND
                    );
                }
                entity.setCode(request.getSanitizedCode());
            }

            // Validate status if being updated
            if (request.getStatusId() != null) {
                StatusEntity status = statusRepository.findById(request.getStatusId())
                        .orElseThrow(() -> {
                            log.warn("Status not found with ID: {}", request.getStatusId());
                            return new ResourceNotFoundException("StatusEntity", request.getStatusId().toString(), ErrorCode.NOT_FOUND);
                        });
                
                if (status.getDeletedAt() != null) {
                    log.warn("Status with ID '{}' is deleted", request.getStatusId());
                    throw new BusinessException(
                        "El estado especificado no está activo",
                        ErrorCode.NOT_FOUND
                    );
                }
                entity.setStatusId(request.getStatusId());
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

            EntityTypeDict updated = repository.save(entity);
            log.info("Entity type updated successfully: {}", updated.getId());
            return mapToResponseDto(updated);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error updating entity type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar el tipo de entidad: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an entity type dictionary entry (soft delete)
     */
    public EntityTypeDictResponseDto delete(UUID id) {
        log.info("Deleting entity type: {}", id);
        
        EntityTypeDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Entity type not found with ID: {}", id);
                    return new ResourceNotFoundException("EntityTypeDict", id.toString(), ErrorCode.NOT_FOUND);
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

            EntityTypeDict deleted = repository.save(entity);
            log.info("Entity type deleted successfully: {}", deleted.getId());
            return mapToResponseDto(deleted);
        } catch (Exception e) {
            log.error("Error deleting entity type: {}", e.getMessage(), e);
            throw new RuntimeException("Error al eliminar el tipo de entidad: " + e.getMessage(), e);
        }
    }

    /**
     * Maps EntityTypeDict entity to EntityTypeDictResponseDto
     */
    private EntityTypeDictResponseDto mapToResponseDto(EntityTypeDict entity) {
        EntityTypeDictResponseDto.StatusInfo statusInfo = null;
        if (entity.getStatus() != null) {
            statusInfo = EntityTypeDictResponseDto.StatusInfo.builder()
                    .id(entity.getStatus().getId())
                    .code(entity.getStatus().getCode())
                    .name(entity.getStatus().getName())
                    .build();
        }

        return EntityTypeDictResponseDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .status(statusInfo)
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }
}

