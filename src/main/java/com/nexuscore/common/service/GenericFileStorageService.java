package com.nexuscore.common.service;

import com.nexuscore.common.dto.FileStorageResultDTO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class GenericFileStorageService {

    @Value("${file.storage.base-path}")
    private String basePath;

    @Value("${file.storage.public-base-url}")
    private String publicBaseUrl;

    @Value("${file.storage.max-file-size}")
    private String maxFileSizeConfig;

    @Value("${file.storage.allowed-extensions}")
    private String allowedExtensionsConfig;

    private List<String> allowedExtensions;
    private long maxFileSizeBytes;

    @PostConstruct
    private void init() {
        allowedExtensions = Arrays.stream(allowedExtensionsConfig.split(","))
                .map(String::toLowerCase)
                .toList();

        // Convierte "10MB" → 10 * 1024 * 1024 bytes
        String size = maxFileSizeConfig.toUpperCase().replace("MB", "").trim();
        maxFileSizeBytes = Long.parseLong(size) * 1024 * 1024;

        log.info("Configuración de almacenamiento cargada correctamente:");
        log.info("-> Base path: {}", basePath);
        log.info("-> Tamaño máximo: {} bytes", maxFileSizeBytes);
        log.info("-> Extensiones permitidas: {}", allowedExtensions);
    }

    public FileStorageResultDTO storeFile(MultipartFile file, UUID tenantId, UUID processId, String documentType) throws IOException {
        validateFile(file);

        Path uploadDir = Paths.get(basePath, tenantId.toString(), processId.toString());
        Files.createDirectories(uploadDir);

        String fileName = generateFileName(documentType, file);
        Path filePath = uploadDir.resolve(fileName);
        String relativeUrl = String.format("%s/%s/%s/%s",
                publicBaseUrl, tenantId, processId, fileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        log.info("Archivo '{}' almacenado correctamente en {}", fileName, filePath);
        return FileStorageResultDTO.builder()
                .fileUrl(relativeUrl)
                .filePath(filePath.toString())
                .mimeType(file.getContentType())
                .size(file.getSize())
                .build();
    }

    public Resource loadFileAsResource(UUID tenantId, UUID processId, String fileName) throws IOException {
        Path filePath = Paths.get(basePath, tenantId.toString(), processId.toString(), fileName);
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new FileNotFoundException("Archivo no encontrado: " + fileName);
        }
    }

    public void deleteFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Files.deleteIfExists(path);
        log.info("🗑 Archivo eliminado: {}", filePath);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío o no fue enviado.");
        }

        String extension = Objects.requireNonNull(FilenameUtils.getExtension(file.getOriginalFilename())).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException("Formato no permitido: ." + extension +
                    ". Permitidos: " + allowedExtensions); //TODO: Validate security of this
        }

        if (file.getSize() > maxFileSizeBytes) {
            throw new IllegalArgumentException("El archivo excede el tamaño máximo permitido (" + maxFileSizeConfig + ").");
        }

        log.debug("📦 Archivo validado: {} ({} bytes, .{})", file.getOriginalFilename(), file.getSize(), extension);
    }

    private String generateFileName(String documentType, MultipartFile file) {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return String.format("%s_%s.%s", documentType.toUpperCase(), timestamp, extension);
    }
}

