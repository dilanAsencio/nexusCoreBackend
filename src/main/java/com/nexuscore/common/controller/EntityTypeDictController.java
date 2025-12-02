package com.nexuscore.common.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.dict.EntityTypeDictCreateDto;
import com.nexuscore.common.dto.dict.EntityTypeDictResponseDto;
import com.nexuscore.common.dto.dict.EntityTypeDictUpdateDto;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.service.EntityTypeDictService;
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
 * Controller for managing entity type dictionary entries.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/entity-types")
@RequiredArgsConstructor
@Tag(name = "Entity Types", description = "Gestión de tipos de entidad")
public class EntityTypeDictController {

    private final EntityTypeDictService service;

    @Operation(summary = "Crear un nuevo tipo de entidad")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tipo de entidad creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('ENTITY_TYPE:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<EntityTypeDictResponseDto>> create(
            @Valid @RequestBody EntityTypeDictCreateDto request) {
        try {
            EntityTypeDictResponseDto data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Tipo de entidad creado exitosamente", data));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating entity type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al crear el tipo de entidad"));
        }
    }

    @Operation(summary = "Listar todos los tipos de entidad activos")
    @GetMapping
    @PreAuthorize("hasAuthority('ENTITY_TYPE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<EntityTypeDictResponseDto>>> findAll() {
        try {
            List<EntityTypeDictResponseDto> data = service.findAll();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error listing entity types: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al listar los tipos de entidad"));
        }
    }

    @Operation(summary = "Obtener un tipo de entidad por su ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ENTITY_TYPE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<EntityTypeDictResponseDto>> findById(@PathVariable UUID id) {
        try {
            EntityTypeDictResponseDto data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding entity type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar el tipo de entidad"));
        }
    }

    @Operation(summary = "Obtener un tipo de entidad por su código")
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('ENTITY_TYPE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<EntityTypeDictResponseDto>> findByCode(@PathVariable String code) {
        try {
            EntityTypeDictResponseDto data = service.findByCode(code);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding entity type by code: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar el tipo de entidad"));
        }
    }

    @Operation(summary = "Actualizar un tipo de entidad existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ENTITY_TYPE:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<EntityTypeDictResponseDto>> update(
            @PathVariable UUID id, @Valid @RequestBody EntityTypeDictUpdateDto request) {
        try {
            EntityTypeDictResponseDto data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Tipo de entidad actualizado exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating entity type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al actualizar el tipo de entidad"));
        }
    }

    @Operation(summary = "Eliminar un tipo de entidad (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ENTITY_TYPE:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<EntityTypeDictResponseDto>> delete(@PathVariable UUID id) {
        try {
            EntityTypeDictResponseDto data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Tipo de entidad eliminado exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting entity type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al eliminar el tipo de entidad"));
        }
    }
}

