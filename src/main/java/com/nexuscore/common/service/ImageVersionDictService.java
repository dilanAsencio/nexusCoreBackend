package com.nexuscore.common.service;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.dto.dict.ImageVersionDictCreateDto;
import com.nexuscore.common.dto.dict.ImageVersionDictResponseDto;
import com.nexuscore.common.dto.dict.ImageVersionDictUpdateDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.ImageVersionDict;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.ImageVersionDictRepository;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing image version dictionary entries.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ImageVersionDictService {

    private final ImageVersionDictRepository repository;
    private final StatusRepository statusRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new image version dictionary entry
     */
    public ImageVersionDictResponseDto create(ImageVersionDictCreateDto request) {
        log.info("Creating image version: {}", request.getCode());
        
        try {
            // Validate code uniqueness
            if (repository.existsByCode(request.getSanitizedCode())) {
                log.warn("Image version with code '{}' already exists", request.getSanitizedCode());
                throw new BusinessException(
                    "Ya existe una versión de imagen con el código: " + request.getSanitizedCode(),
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

            ImageVersionDict entity = ImageVersionDict.builder()
                    .code(request.getSanitizedCode())
                    .name(request.getSanitizedName())
                    .description(request.getSanitizedDescription())
                    .width(request.getWidth())
                    .height(request.getHeight())
                    .quality(request.getQuality() != null ? request.getQuality() : BigDecimal.valueOf(0.85))
                    .format(request.getFormat() != null ? request.getFormat() : "JPEG")
                    .statusId(request.getStatusId())
                    .isActive(true)
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            ImageVersionDict saved = repository.save(entity);
            log.info("Image version created successfully: {}", saved.getId());
            return mapToResponseDto(saved);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error creating image version: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear la versión de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all active image versions
     */
    @Transactional(readOnly = true)
    public List<ImageVersionDictResponseDto> findAll() {
        try {
            return repository.findAllActive().stream()
                    .map(this::mapToResponseDto)
                    .toList();
        } catch (Exception e) {
            log.error("Error listing image versions: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar las versiones de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Finds an image version by ID
     */
    @Transactional(readOnly = true)
    public ImageVersionDictResponseDto findById(UUID id) {
        ImageVersionDict entity = repository.findByIdAndActive(id)
                .orElseThrow(() -> {
                    log.warn("Image version not found with ID: {}", id);
                    return new ResourceNotFoundException("ImageVersionDict", id.toString(), ErrorCode.NOT_FOUND);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Finds an image version by code
     */
    @Transactional(readOnly = true)
    public ImageVersionDictResponseDto findByCode(String code) {
        ImageVersionDict entity = repository.findByCodeAndActive(code)
                .orElseThrow(() -> {
                    log.warn("Image version not found with code: {}", code);
                    return new ResourceNotFoundException("ImageVersionDict", code, ErrorCode.NOT_FOUND);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Updates an image version dictionary entry
     */
    public ImageVersionDictResponseDto update(UUID id, ImageVersionDictUpdateDto request) {
        log.info("Updating image version: {}", id);
        
        ImageVersionDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Image version not found with ID: {}", id);
                    return new ResourceNotFoundException("ImageVersionDict", id.toString(), ErrorCode.NOT_FOUND);
                });

        try {
            // Validate code uniqueness if code is being updated
            if (request.getCode() != null && !request.getSanitizedCode().equals(entity.getCode())) {
                if (repository.existsByCodeAndIdNot(request.getSanitizedCode(), id)) {
                    log.warn("Image version with code '{}' already exists", request.getSanitizedCode());
                    throw new BusinessException(
                        "Ya existe una versión de imagen con el código: " + request.getSanitizedCode(),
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
            if (request.getWidth() != null) {
                entity.setWidth(request.getWidth());
            }
            if (request.getHeight() != null) {
                entity.setHeight(request.getHeight());
            }
            if (request.getQuality() != null) {
                entity.setQuality(request.getQuality());
            }
            if (request.getFormat() != null) {
                entity.setFormat(request.getFormat());
            }
            if (request.getIsActive() != null) {
                entity.setIsActive(request.getIsActive());
            }

            entity.setUpdatedAt(OffsetDateTime.now());
            entity.setUpdatedBy(user);

            ImageVersionDict updated = repository.save(entity);
            log.info("Image version updated successfully: {}", updated.getId());
            return mapToResponseDto(updated);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error updating image version: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar la versión de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an image version dictionary entry (soft delete)
     */
    public ImageVersionDictResponseDto delete(UUID id) {
        log.info("Deleting image version: {}", id);
        
        ImageVersionDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Image version not found with ID: {}", id);
                    return new ResourceNotFoundException("ImageVersionDict", id.toString(), ErrorCode.NOT_FOUND);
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

            ImageVersionDict deleted = repository.save(entity);
            log.info("Image version deleted successfully: {}", deleted.getId());
            return mapToResponseDto(deleted);
        } catch (Exception e) {
            log.error("Error deleting image version: {}", e.getMessage(), e);
            throw new RuntimeException("Error al eliminar la versión de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Maps ImageVersionDict entity to ImageVersionDictResponseDto
     */
    private ImageVersionDictResponseDto mapToResponseDto(ImageVersionDict entity) {
        ImageVersionDictResponseDto.StatusInfo statusInfo = null;
        if (entity.getStatus() != null) {
            statusInfo = ImageVersionDictResponseDto.StatusInfo.builder()
                    .id(entity.getStatus().getId())
                    .code(entity.getStatus().getCode())
                    .name(entity.getStatus().getName())
                    .build();
        }

        return ImageVersionDictResponseDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .width(entity.getWidth())
                .height(entity.getHeight())
                .quality(entity.getQuality())
                .format(entity.getFormat())
                .status(statusInfo)
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }
}

