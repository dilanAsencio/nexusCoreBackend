package com.nexuscore.common.service;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.dto.dict.ImageCategoryDictCreateDto;
import com.nexuscore.common.dto.dict.ImageCategoryDictResponseDto;
import com.nexuscore.common.dto.dict.ImageCategoryDictUpdateDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.ImageCategoryDict;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.ImageCategoryDictRepository;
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
 * Service for managing image category dictionary entries.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ImageCategoryDictService {

    private final ImageCategoryDictRepository repository;
    private final StatusRepository statusRepository;
    private final UserRepository userRepository;

    /**
     * Creates a new image category dictionary entry
     */
    public ImageCategoryDictResponseDto create(ImageCategoryDictCreateDto request) {
        log.info("Creating image category: {}", request.getCode());
        
        try {
            // Validate code uniqueness
            if (repository.existsByCode(request.getSanitizedCode())) {
                log.warn("Image category with code '{}' already exists", request.getSanitizedCode());
                throw new BusinessException(
                    "Ya existe una categoría de imagen con el código: " + request.getSanitizedCode(),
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

            ImageCategoryDict entity = ImageCategoryDict.builder()
                    .code(request.getSanitizedCode())
                    .name(request.getSanitizedName())
                    .description(request.getSanitizedDescription())
                    .statusId(request.getStatusId())
                    .isActive(true)
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            ImageCategoryDict saved = repository.save(entity);
            log.info("Image category created successfully: {}", saved.getId());
            return mapToResponseDto(saved);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error creating image category: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear la categoría de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all active image categories
     */
    @Transactional(readOnly = true)
    public List<ImageCategoryDictResponseDto> findAll() {
        try {
            return repository.findAllActive().stream()
                    .map(this::mapToResponseDto)
                    .toList();
        } catch (Exception e) {
            log.error("Error listing image categories: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar las categorías de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Finds an image category by ID
     */
    @Transactional(readOnly = true)
    public ImageCategoryDictResponseDto findById(UUID id) {
        ImageCategoryDict entity = repository.findByIdAndActive(id)
                .orElseThrow(() -> {
                    log.warn("Image category not found with ID: {}", id);
                    return new ResourceNotFoundException("ImageCategoryDict", id.toString(), ErrorCode.NOT_FOUND);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Finds an image category by code
     */
    @Transactional(readOnly = true)
    public ImageCategoryDictResponseDto findByCode(String code) {
        ImageCategoryDict entity = repository.findByCodeAndActive(code)
                .orElseThrow(() -> {
                    log.warn("Image category not found with code: {}", code);
                    return new ResourceNotFoundException("ImageCategoryDict", code, ErrorCode.NOT_FOUND);
                });
        return mapToResponseDto(entity);
    }

    /**
     * Updates an image category dictionary entry
     */
    public ImageCategoryDictResponseDto update(UUID id, ImageCategoryDictUpdateDto request) {
        log.info("Updating image category: {}", id);
        
        ImageCategoryDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Image category not found with ID: {}", id);
                    return new ResourceNotFoundException("ImageCategoryDict", id.toString(), ErrorCode.NOT_FOUND);
                });

        try {
            // Validate code uniqueness if code is being updated
            if (request.getCode() != null && !request.getSanitizedCode().equals(entity.getCode())) {
                if (repository.existsByCodeAndIdNot(request.getSanitizedCode(), id)) {
                    log.warn("Image category with code '{}' already exists", request.getSanitizedCode());
                    throw new BusinessException(
                        "Ya existe una categoría de imagen con el código: " + request.getSanitizedCode(),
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

            ImageCategoryDict updated = repository.save(entity);
            log.info("Image category updated successfully: {}", updated.getId());
            return mapToResponseDto(updated);

        } catch (BusinessException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error updating image category: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar la categoría de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an image category dictionary entry (soft delete)
     */
    public ImageCategoryDictResponseDto delete(UUID id) {
        log.info("Deleting image category: {}", id);
        
        ImageCategoryDict entity = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Image category not found with ID: {}", id);
                    return new ResourceNotFoundException("ImageCategoryDict", id.toString(), ErrorCode.NOT_FOUND);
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

            ImageCategoryDict deleted = repository.save(entity);
            log.info("Image category deleted successfully: {}", deleted.getId());
            return mapToResponseDto(deleted);
        } catch (Exception e) {
            log.error("Error deleting image category: {}", e.getMessage(), e);
            throw new RuntimeException("Error al eliminar la categoría de imagen: " + e.getMessage(), e);
        }
    }

    /**
     * Maps ImageCategoryDict entity to ImageCategoryDictResponseDto
     */
    private ImageCategoryDictResponseDto mapToResponseDto(ImageCategoryDict entity) {
        ImageCategoryDictResponseDto.StatusInfo statusInfo = null;
        if (entity.getStatus() != null) {
            statusInfo = ImageCategoryDictResponseDto.StatusInfo.builder()
                    .id(entity.getStatus().getId())
                    .code(entity.getStatus().getCode())
                    .name(entity.getStatus().getName())
                    .build();
        }

        return ImageCategoryDictResponseDto.builder()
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

