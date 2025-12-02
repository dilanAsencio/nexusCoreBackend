package com.nexuscore.common.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.dict.ImageVersionDictCreateDto;
import com.nexuscore.common.dto.dict.ImageVersionDictResponseDto;
import com.nexuscore.common.dto.dict.ImageVersionDictUpdateDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.service.ImageVersionDictService;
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
 * Controller for managing image version dictionary entries.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/image-versions")
@RequiredArgsConstructor
@Tag(name = "Image Versions", description = "Gestión de versiones de imágenes")
public class ImageVersionDictController {

    private final ImageVersionDictService service;

    @Operation(summary = "Crear una nueva versión de imagen")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Versión creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('IMAGE_VERSION:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageVersionDictResponseDto>> create(
            @Valid @RequestBody ImageVersionDictCreateDto request) {
        try {
            ImageVersionDictResponseDto data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Versión de imagen creada exitosamente", data));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating image version: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al crear la versión de imagen"));
        }
    }

    @Operation(summary = "Listar todas las versiones de imagen activas")
    @GetMapping
    @PreAuthorize("hasAuthority('IMAGE_VERSION:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<ImageVersionDictResponseDto>>> findAll() {
        try {
            List<ImageVersionDictResponseDto> data = service.findAll();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error listing image versions: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al listar las versiones de imagen"));
        }
    }

    @Operation(summary = "Obtener una versión de imagen por su ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE_VERSION:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageVersionDictResponseDto>> findById(@PathVariable UUID id) {
        try {
            ImageVersionDictResponseDto data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding image version: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar la versión de imagen"));
        }
    }

    @Operation(summary = "Obtener una versión de imagen por su código")
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('IMAGE_VERSION:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageVersionDictResponseDto>> findByCode(@PathVariable String code) {
        try {
            ImageVersionDictResponseDto data = service.findByCode(code);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding image version by code: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar la versión de imagen"));
        }
    }

    @Operation(summary = "Actualizar una versión de imagen existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE_VERSION:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageVersionDictResponseDto>> update(
            @PathVariable UUID id, @Valid @RequestBody ImageVersionDictUpdateDto request) {
        try {
            ImageVersionDictResponseDto data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Versión de imagen actualizada exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating image version: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al actualizar la versión de imagen"));
        }
    }

    @Operation(summary = "Eliminar una versión de imagen (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('IMAGE_VERSION:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ImageVersionDictResponseDto>> delete(@PathVariable UUID id) {
        try {
            ImageVersionDictResponseDto data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Versión de imagen eliminada exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting image version: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al eliminar la versión de imagen"));
        }
    }
}

