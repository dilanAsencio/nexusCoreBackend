package com.nexuscore.common.service;

import com.nexuscore.common.dto.ImageProcessingResultDto;
import com.nexuscore.common.model.ImageVersionDict;
import com.nexuscore.common.repository.ImageVersionDictRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.ImageWriteParam;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Service for processing images and generating different versions.
 * Uses Thumbnailator library for image manipulation.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageProcessingService {

    private final ImageVersionDictRepository imageVersionDictRepository;

    @Value("${file.storage.public-base-url:/files}")
    private String publicBaseUrl;

    /**
     * Processes an image and generates all configured versions.
     * 
     * @param originalFile Original image file
     * @param basePath Base path for storing processed images
     * @param categoryCode Category code for URL generation
     * @param entityType Entity type for URL generation
     * @param entityId Entity ID for URL generation
     * @return List of processing results for each version
     */
    public List<ImageProcessingResultDto> processImage(
            MultipartFile originalFile,
            Path basePath,
            String categoryCode,
            String entityTypeCode,
            UUID entityId,
            int versionNumber) throws IOException {

        log.info("Processing image: {} for entity {}/{} (v{})", 
            originalFile.getOriginalFilename(), entityTypeCode, entityId, versionNumber);

        // Get all active image versions from dictionary
        List<ImageVersionDict> versions = imageVersionDictRepository.findAllActive();
        
        if (versions.isEmpty()) {
            log.warn("No active image versions found in dictionary");
            return new ArrayList<>();
        }

        // Read original image
        BufferedImage originalImage = ImageIO.read(originalFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("No se pudo leer la imagen original");
        }

        String originalExtension = FilenameUtils.getExtension(originalFile.getOriginalFilename());
        List<ImageProcessingResultDto> results = new ArrayList<>();

        // Process each version
        for (ImageVersionDict version : versions) {
            try {
                ImageProcessingResultDto result = processVersion(
                        originalImage,
                        originalExtension,
                        version,
                        basePath,
                        categoryCode,
                        entityTypeCode,
                        entityId,
                        versionNumber
                );
                results.add(result);
                log.debug("Generated version {} for image", version.getCode());
            } catch (Exception e) {
                log.error("Error processing version {}: {}", version.getCode(), e.getMessage(), e);
                // Continue with other versions even if one fails
            }
        }

        log.info("Processed {} versions for image", results.size());
        return results;
    }

    /**
     * Processes a single version of the image.
     */
    private ImageProcessingResultDto processVersion(
            BufferedImage originalImage,
            String originalExtension,
            ImageVersionDict version,
            Path basePath,
            String categoryCode,
            String entityTypeCode,
            UUID entityId,
            int versionNumber) throws IOException {

        String versionCode = version.getCode();
        String outputFormat = determineOutputFormat(version.getFormat(), originalExtension, originalImage, versionCode);
        String fileName = String.format("%s_v%d_%s.%s", entityId, versionNumber, versionCode, outputFormat.toLowerCase());
        
        Path versionDir = basePath.resolve("images").resolve(categoryCode).resolve(entityTypeCode).resolve(entityId.toString());
        Files.createDirectories(versionDir);
        Path filePath = versionDir.resolve(fileName);

        BufferedImage processedImage;
        int finalWidth = originalImage.getWidth();
        int finalHeight = originalImage.getHeight();

        // Handle ORIGINAL version - no processing
        if ("ORIGINAL".equals(versionCode)) {
            processedImage = originalImage;
        } else {
            // Process image according to version configuration
            processedImage = processImageWithConfig(originalImage, version, versionCode, originalExtension);
            finalWidth = processedImage.getWidth();
            finalHeight = processedImage.getHeight();
        }

        // Save processed image
        saveImage(processedImage, outputFormat, filePath);
        long fileSize = Files.size(filePath);

        // Generate URL
        String fileUrl = String.format("%simages/%s/%s/%s/%s",
                publicBaseUrl, categoryCode, entityTypeCode, entityId, fileName);

        String mimeType = getMimeType(outputFormat);

        return ImageProcessingResultDto.builder()
                .versionId(version.getId())
                .versionCode(versionCode)
                .filePath(filePath.toString())
                .fileUrl(fileUrl)
                .width(finalWidth)
                .height(finalHeight)
                .fileSize(fileSize)
                .mimeType(mimeType)
                .build();
    }

    /**
     * Processes image according to version configuration.
     */
    private BufferedImage processImageWithConfig(
            BufferedImage originalImage, 
            ImageVersionDict version, 
            String versionCode,
            String originalExtension) throws IOException {
        Thumbnails.Builder<BufferedImage> builder = Thumbnails.of(originalImage);

        // Apply resize if dimensions are specified
        if (version.getWidth() != null && version.getHeight() != null) {
            builder.size(version.getWidth(), version.getHeight());
            builder.crop(Positions.CENTER);
        } else if (version.getWidth() != null) {
            builder.width(version.getWidth());
        } else if (version.getHeight() != null) {
            builder.height(version.getHeight());
        }

        // Determine output format based on version code and image properties
        String outputFormat = determineOutputFormat(version.getFormat(), originalExtension, originalImage, versionCode);
        
        // Apply quality if specified (for JPEG)
        if (version.getQuality() != null && !"PNG".equalsIgnoreCase(outputFormat) && !"WEBP".equalsIgnoreCase(outputFormat)) {
            builder.outputQuality(version.getQuality().doubleValue());
        }

        // Set output format (except for WEBP which will be handled separately)
        if (!"WEBP".equalsIgnoreCase(outputFormat) && !"ORIGINAL".equals(versionCode)) {
            if ("JPEG".equalsIgnoreCase(outputFormat) || "JPG".equalsIgnoreCase(outputFormat)) {
                builder.outputFormat("JPEG");
            } else if ("PNG".equalsIgnoreCase(outputFormat)) {
                builder.outputFormat("PNG");
            }
        }

        return builder.asBufferedImage();
    }

    /**
     * Determines output format based on version configuration, original extension, and image properties.
     */
    private String determineOutputFormat(String versionFormat, String originalExtension, BufferedImage image, String versionCode) {
        // ORIGINAL version: keep original format
        if ("ORIGINAL".equals(versionCode)) {
            return originalExtension.toUpperCase();
        }

        // WEBP version: always use WEBP
        if ("WEBP".equalsIgnoreCase(versionFormat) || "WEBP".equals(versionCode)) {
            return "WEBP";
        }

        // OPTIMIZED version: convert to JPEG unless PNG has transparency
        if ("OPTIMIZED".equals(versionCode)) {
            if ("PNG".equalsIgnoreCase(originalExtension) && hasTransparency(image)) {
                return "PNG"; // Keep PNG if it has transparency
            }
            return "JPEG"; // Convert to JPEG for web optimization
        }

        // THUMBNAIL version: always use JPEG
        if ("THUMBNAIL".equals(versionCode)) {
            return "JPEG";
        }

        // If version format is specified, use it
        if (versionFormat != null && !versionFormat.trim().isEmpty()) {
            return switch (versionFormat.toUpperCase()) {
                case "PNG" -> "PNG";
                case "JPEG", "JPG" -> "JPEG";
                case "GIF" -> "GIF";
                default -> originalExtension.toUpperCase();
            };
        }

        // Default: keep original format
        return originalExtension.toUpperCase();
    }

    /**
     * Checks if an image has transparency (alpha channel).
     */
    private boolean hasTransparency(BufferedImage image) {
        if (image == null) {
            return false;
        }
        return image.getColorModel().hasAlpha();
    }

    /**
     * Saves an image to disk with the specified format.
     * Handles WEBP format using native library.
     */
    private void saveImage(BufferedImage image, String format, Path filePath) throws IOException {
        if ("WEBP".equalsIgnoreCase(format)) {
            saveAsWebP(image, filePath);
        } else {
            ImageIO.write(image, format, filePath.toFile());
        }
    }

    /**
     * Saves an image as WEBP format using webp-imageio library.
     */
    private void saveAsWebP(BufferedImage image, Path filePath) throws IOException {
        try {
            // Register WEBP ImageWriter
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("webp");
            if (!writers.hasNext()) {
                throw new IOException("No WEBP ImageWriter found. Make sure webp-imageio library is in classpath.");
            }

            ImageWriter writer = writers.next();
            ImageWriteParam writeParam = writer.getDefaultWriteParam();
            
            // Configure compression for WEBP
            if (writeParam.canWriteCompressed()) {
                writeParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                
                // Get available compression types and set one if available
                String[] compressionTypes = writeParam.getCompressionTypes();
                if (compressionTypes != null && compressionTypes.length > 0) {
                    writeParam.setCompressionType(compressionTypes[0]);
                }
                
                // Set compression quality (0.0 to 1.0, where 1.0 is highest quality)
                writeParam.setCompressionQuality(0.85f);
            }

            File outputFile = filePath.toFile();
            try (ImageOutputStream output = ImageIO.createImageOutputStream(outputFile)) {
                writer.setOutput(output);
                writer.write(null, new javax.imageio.IIOImage(image, null, null), writeParam);
            }
            writer.dispose();
        } catch (Exception e) {
            log.error("Error saving WEBP image: {}", e.getMessage(), e);
            // Fallback: save as JPEG if WEBP fails
            log.warn("Falling back to JPEG format for WEBP version");
            ImageIO.write(image, "JPEG", filePath.toFile());
        }
    }

    /**
     * Gets MIME type for a given format.
     */
    private String getMimeType(String format) {
        return switch (format.toUpperCase()) {
            case "JPEG", "JPG" -> "image/jpeg";
            case "PNG" -> "image/png";
            case "GIF" -> "image/gif";
            case "WEBP" -> "image/webp";
            default -> "image/jpeg";
        };
    }
}

