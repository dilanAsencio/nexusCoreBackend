package com.nexuscore.common.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.dict.ImageCategoryDictCreateDto;
import com.nexuscore.common.dto.dict.ImageCategoryDictResponseDto;
import com.nexuscore.common.dto.dict.ImageCategoryDictUpdateDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.service.ImageCategoryDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for managing image category dictionary entries.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/image-categories")
@RequiredArgsConstructor
@Tag(name = "Image Categories", description = "Gestión de categorías de imágenes")
public class ImageCategoryDictController {

    private final ImageCategoryDictService service;

    @Operation(summary = "Crear una nueva categoría de imagen")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('IMAGE_CATEGORY:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageCategoryDictResponseDto>> create(
            @Valid @RequestBody ImageCategoryDictCreateDto request) {
        try {
            ImageCategoryDictResponseDto data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Categoría de imagen creada exitosamente", data));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating image category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al crear la categoría de imagen"));
        }
    }

    @Operation(summary = "Listar todas las categorías de imagen activas")
    @GetMapping
    @PreAuthorize("hasAuthority('IMAGE_CATEGORY:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<ImageCategoryDictResponseDto>>> findAll() {
        try {
            List<ImageCategoryDictResponseDto> data = service.findAll();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error listing image categories: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al listar las categorías de imagen"));
        }
    }

    @Operation(summary = "Obtener una categoría de imagen por su ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE_CATEGORY:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageCategoryDictResponseDto>> findById(@PathVariable UUID id) {
        try {
            ImageCategoryDictResponseDto data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding image category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar la categoría de imagen"));
        }
    }

    @Operation(summary = "Obtener una categoría de imagen por su código")
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('IMAGE_CATEGORY:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageCategoryDictResponseDto>> findByCode(@PathVariable String code) {
        try {
            ImageCategoryDictResponseDto data = service.findByCode(code);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding image category by code: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar la categoría de imagen"));
        }
    }

    @Operation(summary = "Actualizar una categoría de imagen existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE_CATEGORY:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageCategoryDictResponseDto>> update(
            @PathVariable UUID id, @Valid @RequestBody ImageCategoryDictUpdateDto request) {
        try {
            ImageCategoryDictResponseDto data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Categoría de imagen actualizada exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating image category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al actualizar la categoría de imagen"));
        }
    }

    @Operation(summary = "Eliminar una categoría de imagen (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE_CATEGORY:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageCategoryDictResponseDto>> delete(@PathVariable UUID id) {
        try {
            ImageCategoryDictResponseDto data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Categoría de imagen eliminada exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting image category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al eliminar la categoría de imagen"));
        }
    }
}

