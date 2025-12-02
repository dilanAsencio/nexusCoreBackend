package com.nexuscore.common.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.ImageBatchUploadDto;
import com.nexuscore.common.dto.ImageResponseDto;
import com.nexuscore.common.dto.ImageUploadDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Controller for managing images.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
@Tag(name = "Images", description = "Gestión de imágenes")
public class ImageController {

    private final ImageService imageService;

    @Operation(summary = "Subir una imagen única")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Imagen subida exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('IMAGE:UPLOAD') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageResponseDto>> uploadImage(
            @Parameter(description = "ID de la categoría de imagen", required = true)
            @RequestParam("categoryId") @jakarta.validation.constraints.NotNull UUID categoryId,
            @Parameter(description = "ID del tipo de entidad a la que pertenece la imagen", required = true)
            @RequestParam("entityTypeId") @jakarta.validation.constraints.NotNull UUID entityTypeId,
            @Parameter(description = "ID de la entidad a la que pertenece la imagen", required = true)
            @RequestParam("entityId") @jakarta.validation.constraints.NotNull UUID entityId,
            @Parameter(description = "Archivo de imagen", required = true)
            @RequestPart("file") @jakarta.validation.constraints.NotNull MultipartFile file) {
        try {
            ImageUploadDto uploadDto = ImageUploadDto.builder()
                    .categoryId(categoryId)
                    .entityTypeId(entityTypeId)
                    .entityId(entityId)
                    .build();
            ImageResponseDto data = imageService.uploadImage(uploadDto, file);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GenericResponse.success("Imagen subida exitosamente", data));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (IOException e) {
            log.error("Error uploading image: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al procesar la imagen"));
        } catch (Exception e) {
            log.error("Error uploading image: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al subir la imagen"));
        }
    }

    @Operation(summary = "Subir múltiples imágenes en batch")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Imágenes subidas exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping(value = "/upload/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('IMAGE:UPLOAD') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<ImageResponseDto>>> uploadImagesBatch(
            @Parameter(description = "ID de la categoría de imagen", required = true)
            @RequestParam("categoryId") @jakarta.validation.constraints.NotNull UUID categoryId,
            @Parameter(description = "ID del tipo de entidad a la que pertenecen las imágenes", required = true)
            @RequestParam("entityTypeId") @jakarta.validation.constraints.NotNull UUID entityTypeId,
            @Parameter(description = "ID de la entidad a la que pertenecen las imágenes", required = true)
            @RequestParam("entityId") @jakarta.validation.constraints.NotNull UUID entityId,
            @Parameter(description = "Archivos de imagen", required = true)
            @RequestPart("files") @jakarta.validation.constraints.NotNull List<MultipartFile> files) {
        try {
            if (files == null || files.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(GenericResponse.error("Debe proporcionar al menos un archivo"));
            }

            ImageBatchUploadDto uploadDto = ImageBatchUploadDto.builder()
                    .categoryId(categoryId)
                    .entityTypeId(entityTypeId)
                    .entityId(entityId)
                    .build();
            List<ImageResponseDto> data = imageService.uploadImagesBatch(uploadDto, files);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GenericResponse.success("Imágenes subidas exitosamente", data));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (IOException e) {
            log.error("Error uploading images batch: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al procesar las imágenes"));
        } catch (Exception e) {
            log.error("Error uploading images batch: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al subir las imágenes"));
        }
    }

    @Operation(summary = "Obtener una imagen por su ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageResponseDto>> findById(@PathVariable UUID id) {
        try {
            ImageResponseDto data = imageService.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding image: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar la imagen"));
        }
    }

    @Operation(summary = "Listar imágenes con filtros opcionales")
    @GetMapping
    @PreAuthorize("hasAuthority('IMAGE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<ImageResponseDto>>> findAll(
            @Parameter(description = "ID de la categoría (opcional)")
            @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "ID del tipo de entidad (opcional)")
            @RequestParam(required = false) UUID entityTypeId,
            @Parameter(description = "ID de la entidad (opcional)")
            @RequestParam(required = false) UUID entityId) {
        try {
            List<ImageResponseDto> data = imageService.findAll(categoryId, entityTypeId, entityId);
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error listing images: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al listar las imágenes"));
        }
    }

    @Operation(summary = "Eliminar una imagen (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageResponseDto>> deleteImage(@PathVariable UUID id) {
        try {
            ImageResponseDto data = imageService.deleteImage(id);
            return ResponseEntity.ok(GenericResponse.success("Imagen eliminada exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting image: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al eliminar la imagen"));
        }
    }
}

