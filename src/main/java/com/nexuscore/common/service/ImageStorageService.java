package com.nexuscore.common.service;

import com.nexuscore.common.dto.FileStorageResultDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Service for storing images with specific structure and naming conventions.
 * Extends GenericFileStorageService functionality for image-specific needs.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageStorageService {

    private final GenericFileStorageService genericFileStorageService;

    @Value("${file.storage.base-path}")
    private String basePath;

    @Value("${file.storage.public-base-url}")
    private String publicBaseUrl;

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = List.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long MAX_IMAGE_SIZE_BYTES = 10 * 1024 * 1024; // 10MB

    /**
     * Validates that the file is a valid image.
     */
    public void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío o no fue enviado.");
        }

        String extension = Objects.requireNonNull(FilenameUtils.getExtension(file.getOriginalFilename())).toLowerCase();
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Formato de imagen no permitido: ." + extension +
                    ". Permitidos: " + ALLOWED_IMAGE_EXTENSIONS);
        }

        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new IllegalArgumentException("La imagen excede el tamaño máximo permitido (10MB).");
        }

        // Validate MIME type
        String mimeType = file.getContentType();
        if (mimeType == null || !mimeType.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo no es una imagen válida.");
        }

        log.debug("Imagen validada: {} ({} bytes, .{})", file.getOriginalFilename(), file.getSize(), extension);
    }

    /**
     * Stores the original image file in the specified structure.
     * 
     * @param file Image file to store
     * @param categoryCode Category code
     * @param entityTypeCode Entity type code
     * @param entityId Entity ID
     * @return FileStorageResultDTO with file information
     */
    public FileStorageResultDTO storeOriginalImage(
            MultipartFile file,
            String categoryCode,
            String entityTypeCode,
            UUID entityId) throws IOException {

        validateImageFile(file);

        // Create directory structure: /uploads/images/{categoryCode}/{entityTypeCode}/{entityId}/
        Path uploadDir = Paths.get(basePath, "images", categoryCode, entityTypeCode, entityId.toString());
        Files.createDirectories(uploadDir);

        // Generate filename without timestamp: {entityId}_original.{ext}
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String fileName = String.format("%s_original.%s", entityId, extension);
        Path filePath = uploadDir.resolve(fileName);

        // Copy file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Generate URL
        String relativeUrl = String.format("%s/images/%s/%s/%s/%s",
                publicBaseUrl, categoryCode, entityTypeCode, entityId, fileName);

        log.info("Imagen original '{}' almacenada correctamente en {}", fileName, filePath);
        return FileStorageResultDTO.builder()
                .fileUrl(relativeUrl)
                .filePath(filePath.toString())
                .mimeType(file.getContentType())
                .size(file.getSize())
                .build();
    }

    /**
     * Gets the base path for image storage.
     */
    public Path getImageBasePath() {
        return Paths.get(basePath, "images");
    }

    /**
     * Gets the path for a specific image category and entity.
     */
    public Path getImagePath(String categoryCode, String entityTypeCode, UUID entityId) {
        return Paths.get(basePath, "images", categoryCode, entityTypeCode, entityId.toString());
    }
}

