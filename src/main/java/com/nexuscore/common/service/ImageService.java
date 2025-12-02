package com.nexuscore.common.service;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.dto.ImageBatchUploadDto;
import com.nexuscore.common.dto.ImageProcessingResultDto;
import com.nexuscore.common.dto.ImageResponseDto;
import com.nexuscore.common.dto.ImageUploadDto;
import com.nexuscore.common.dto.ImageVersionResponseDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.EntityTypeDict;
import com.nexuscore.common.model.Image;
import com.nexuscore.common.model.ImageCategoryDict;
import com.nexuscore.common.model.ImageVersion;
import com.nexuscore.common.model.ImageVersionDict;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.EntityTypeDictRepository;
import com.nexuscore.common.repository.ImageCategoryDictRepository;
import com.nexuscore.common.repository.ImageRepository;
import com.nexuscore.common.repository.ImageVersionDictRepository;
import com.nexuscore.common.repository.ImageVersionRepository;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.specification.ImageSpecifications;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing images.
 * Handles upload, processing, storage and retrieval of images.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ImageService {

    private final ImageRepository imageRepository;
    private final ImageVersionRepository imageVersionRepository;
    private final ImageCategoryDictRepository imageCategoryDictRepository;
    private final ImageVersionDictRepository imageVersionDictRepository;
    private final EntityTypeDictRepository entityTypeDictRepository;
    private final StatusRepository statusRepository;
    private final UserRepository userRepository;
    private final ImageStorageService imageStorageService;
    private final ImageProcessingService imageProcessingService;

    @Value("${file.storage.base-path}")
    private String basePath;

    /**
     * Uploads a single image and generates all versions.
     */
    public ImageResponseDto uploadImage(ImageUploadDto uploadDto, MultipartFile file) throws IOException {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request", ErrorCode.NOT_FOUND);
        }

        // Validate category
        ImageCategoryDict category = imageCategoryDictRepository.findByIdAndActive(uploadDto.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Image category not found or inactive: {}", uploadDto.getCategoryId());
                    return new ResourceNotFoundException("ImageCategoryDict", uploadDto.getCategoryId().toString(), ErrorCode.NOT_FOUND);
                });

        // Validate entity type
        EntityTypeDict entityType = entityTypeDictRepository.findByIdAndActive(uploadDto.getEntityTypeId())
                .orElseThrow(() -> {
                    log.warn("Entity type not found or inactive: {}", uploadDto.getEntityTypeId());
                    return new ResourceNotFoundException("EntityTypeDict", uploadDto.getEntityTypeId().toString(), ErrorCode.NOT_FOUND);
                });

        log.info("Uploading image for entity {}/{}", entityType.getCode(), uploadDto.getEntityId());

        // Contar imágenes activas existentes para esta entidad y categoría
        // La versión siempre empieza desde 1
        int existingImageCount = imageRepository.countByEntityIdAndCategoryIdAndIsActive(
            uploadDto.getEntityId(), 
            uploadDto.getCategoryId()
        );
        int versionNumber = existingImageCount + 1;
        // Asegurar que siempre empiece desde 1
        if (versionNumber < 1) {
            versionNumber = 1;
        }
        log.info("This will be version v{} for entity {} ({} existing images)", 
            versionNumber, uploadDto.getEntityId(), existingImageCount);

        // Validate image file
        imageStorageService.validateImageFile(file);

        // Get default status (ACTIVE)
        StatusEntity status = statusRepository.findByCode("ACTIVE")
                .orElseThrow(() -> {
                    log.error("ACTIVE status not found in database");
                    return new BusinessException("Estado ACTIVE no encontrado en la base de datos", ErrorCode.NOT_FOUND);
                });

        UUID currentUserId = SecurityUtils.getCurrentUserId();

        // Create image entity
        Image image = Image.builder()
                .tenantId(tenantId)
                .categoryId(uploadDto.getCategoryId())
                .entityTypeId(uploadDto.getEntityTypeId())
                .entityId(uploadDto.getEntityId())
                .originalFilename(file.getOriginalFilename())
                .mimeType(file.getContentType())
                .fileSize(file.getSize())
                .statusId(status.getId())
                .isActive(true)
                .uploadedAt(OffsetDateTime.now())
                .uploadedBy(currentUserId)
                .build();

        Image savedImage = imageRepository.save(image);
        log.info("Image entity created: {}", savedImage.getId());

        // Process image and generate versions
        Path imageBasePath = Paths.get(basePath);
        List<ImageProcessingResultDto> processingResults = imageProcessingService.processImage(
                file,
                imageBasePath,
                category.getCode(),
                entityType.getCode(),
                uploadDto.getEntityId(),
                versionNumber
        );

        // Create image version records
        List<ImageVersion> imageVersions = new ArrayList<>();
        for (ImageProcessingResultDto result : processingResults) {
            ImageVersion imageVersion = ImageVersion.builder()
                    .imageId(savedImage.getId())
                    .versionId(result.getVersionId())
                    .filePath(result.getFilePath())
                    .fileUrl(result.getFileUrl())
                    .width(result.getWidth())
                    .height(result.getHeight())
                    .fileSize(result.getFileSize())
                    .mimeType(result.getMimeType())
                    .createdAt(OffsetDateTime.now())
                    .build();
            imageVersions.add(imageVersion);
        }

        imageVersionRepository.saveAll(imageVersions);
        log.info("Created {} image versions for image {}", imageVersions.size(), savedImage.getId());

        // Load image with versions for response
        savedImage = imageRepository.findById(savedImage.getId()).orElse(savedImage);
        return mapToResponseDto(savedImage);
    }

    /**
     * Uploads multiple images in batch.
     */
    public List<ImageResponseDto> uploadImagesBatch(ImageBatchUploadDto uploadDto, List<MultipartFile> files) throws IOException {
        EntityTypeDict entityType = entityTypeDictRepository.findByIdAndActive(uploadDto.getEntityTypeId())
                .orElseThrow(() -> {
                    log.warn("Entity type not found or inactive: {}", uploadDto.getEntityTypeId());
                    return new ResourceNotFoundException("EntityTypeDict", uploadDto.getEntityTypeId().toString(), ErrorCode.NOT_FOUND);
                });

        log.info("Uploading {} images in batch for entity {}/{}", files.size(), entityType.getCode(), uploadDto.getEntityId());

        List<ImageResponseDto> results = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                ImageUploadDto singleUpload = ImageUploadDto.builder()
                        .categoryId(uploadDto.getCategoryId())
                        .entityTypeId(uploadDto.getEntityTypeId())
                        .entityId(uploadDto.getEntityId())
                        .build();
                ImageResponseDto result = uploadImage(singleUpload, file);
                results.add(result);
            } catch (Exception e) {
                log.error("Error uploading image {} in batch: {}", file.getOriginalFilename(), e.getMessage(), e);
                // Continue with other images
            }
        }

        log.info("Batch upload completed: {}/{} images uploaded successfully", results.size(), files.size());
        return results;
    }

    /**
     * Finds an image by ID.
     */
    @Transactional(readOnly = true)
    public ImageResponseDto findById(UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request", ErrorCode.NOT_FOUND);
        }

        Image image = imageRepository.findByIdAndTenantIdAndActive(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("Image not found with ID: {} for tenant: {}", id, tenantId);
                    return new ResourceNotFoundException("Image", id.toString(), ErrorCode.NOT_FOUND);
                });

        return mapToResponseDto(image);
    }

    /**
     * Finds images with optional filters using Specifications.
     */
    @Transactional(readOnly = true)
    public List<ImageResponseDto> findAll(UUID categoryId, UUID entityTypeId, UUID entityId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request", ErrorCode.NOT_FOUND);
        }

        Specification<Image> spec = ImageSpecifications.buildSpecification(
                tenantId, categoryId, entityTypeId, entityId);
        
        Sort sort = Sort.by(Sort.Direction.DESC, "uploadedAt");
        List<Image> images = imageRepository.findAll(spec, sort);

        return images.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Deletes an image (soft delete).
     */
    public ImageResponseDto deleteImage(UUID id) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("No se pudo resolver el tenant desde la request", ErrorCode.NOT_FOUND);
        }

        Image image = imageRepository.findByIdAndTenantIdAndActive(id, tenantId)
                .orElseThrow(() -> {
                    log.warn("Image not found with ID: {} for tenant: {}", id, tenantId);
                    return new ResourceNotFoundException("Image", id.toString(), ErrorCode.NOT_FOUND);
                });

        image.setIsActive(false);
        Image deleted = imageRepository.save(image);
        log.info("Image soft deleted: {}", deleted.getId());

        return mapToResponseDto(deleted);
    }

    /**
     * Maps Image entity to ImageResponseDto.
     * Ensures consistent structure by including all configured versions,
     * even if some are missing.
     */
    private ImageResponseDto mapToResponseDto(Image image) {
        // Load existing versions
        List<ImageVersion> existingVersions = imageVersionRepository.findByImageId(image.getId());
        
        // Get all active version configurations from dictionary
        List<ImageVersionDict> allVersionConfigs = imageVersionDictRepository.findAllActive();
        
        // Create a map of existing versions by versionId for quick lookup
        java.util.Map<UUID, ImageVersion> versionsMap = existingVersions.stream()
                .collect(Collectors.toMap(ImageVersion::getVersionId, v -> v));
        
        // Build version DTOs - include all configured versions
        List<ImageVersionResponseDto> versionDtos = allVersionConfigs.stream()
                .map(versionConfig -> {
                    ImageVersion existingVersion = versionsMap.get(versionConfig.getId());
                    if (existingVersion != null) {
                        // Version exists, map it
                        return mapVersionToDto(existingVersion);
                    } else {
                        // Version doesn't exist yet, create empty DTO with version info
                        return ImageVersionResponseDto.builder()
                                .version(ImageVersionResponseDto.VersionInfo.builder()
                                        .id(versionConfig.getId())
                                        .code(versionConfig.getCode())
                                        .name(versionConfig.getName())
                                        .build())
                                .fileUrl(null)
                                .filePath(null)
                                .width(null)
                                .height(null)
                                .fileSize(null)
                                .mimeType(null)
                                .build();
                    }
                })
                .collect(Collectors.toList());
        
        // Map category
        ImageResponseDto.CategoryInfo categoryInfo = null;
        if (image.getCategory() != null) {
            categoryInfo = ImageResponseDto.CategoryInfo.builder()
                    .id(image.getCategory().getId())
                    .code(image.getCategory().getCode())
                    .name(image.getCategory().getName())
                    .build();
        }

        // Map status
        ImageResponseDto.StatusInfo statusInfo = null;
        if (image.getStatus() != null) {
            statusInfo = ImageResponseDto.StatusInfo.builder()
                    .id(image.getStatus().getId())
                    .code(image.getStatus().getCode())
                    .name(image.getStatus().getName())
                    .build();
        }

        // Map uploaded by
        ImageResponseDto.UserInfo userInfo = null;
        if (image.getUploadedByUser() != null) {
            userInfo = ImageResponseDto.UserInfo.builder()
                    .id(image.getUploadedByUser().getId())
                    .username(image.getUploadedByUser().getUsername())
                    .email(image.getUploadedByUser().getEmail())
                    .build();
        }

        ImageResponseDto.EntityTypeInfo entityTypeInfo = null;
        if (image.getEntityType() != null) {
            entityTypeInfo = ImageResponseDto.EntityTypeInfo.builder()
                    .id(image.getEntityType().getId())
                    .code(image.getEntityType().getCode())
                    .name(image.getEntityType().getName())
                    .build();
        }

        return ImageResponseDto.builder()
                .id(image.getId())
                .category(categoryInfo)
                .entityType(entityTypeInfo)
                .entityId(image.getEntityId())
                .originalFilename(image.getOriginalFilename())
                .mimeType(image.getMimeType())
                .fileSize(image.getFileSize())
                .status(statusInfo)
                .versions(versionDtos)
                .isActive(image.getIsActive())
                .uploadedAt(image.getUploadedAt())
                .uploadedBy(userInfo)
                .build();
    }

    /**
     * Maps ImageVersion entity to ImageVersionResponseDto.
     */
    private ImageVersionResponseDto mapVersionToDto(ImageVersion imageVersion) {
        ImageVersionResponseDto.VersionInfo versionInfo = null;
        if (imageVersion.getVersion() != null) {
            versionInfo = ImageVersionResponseDto.VersionInfo.builder()
                    .id(imageVersion.getVersion().getId())
                    .code(imageVersion.getVersion().getCode())
                    .name(imageVersion.getVersion().getName())
                    .build();
        }

        return ImageVersionResponseDto.builder()
                .id(imageVersion.getId())
                .version(versionInfo)
                .fileUrl(imageVersion.getFileUrl())
                .filePath(imageVersion.getFilePath())
                .width(imageVersion.getWidth())
                .height(imageVersion.getHeight())
                .fileSize(imageVersion.getFileSize())
                .mimeType(imageVersion.getMimeType())
                .build();
    }
}

