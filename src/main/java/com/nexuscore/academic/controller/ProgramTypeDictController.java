package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.dict.ProgramTypeDictCreateDto;
import com.nexuscore.academic.dto.dict.ProgramTypeDictResponseDto;
import com.nexuscore.academic.dto.dict.ProgramTypeDictUpdateDto;
import com.nexuscore.academic.service.ProgramTypeDictService;
import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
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
 * Controller for managing program type dictionary entries.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/program-types")
@RequiredArgsConstructor
@Tag(name = "Program Types", description = "Gestión de tipos de programas internacionales")
public class ProgramTypeDictController {

    private final ProgramTypeDictService service;

    @Operation(summary = "Crear un nuevo tipo de programa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tipo de programa creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('PROGRAM_TYPE:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ProgramTypeDictResponseDto>> create(
            @Valid @RequestBody ProgramTypeDictCreateDto request) {
        try {
            ProgramTypeDictResponseDto data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Tipo de programa creado exitosamente", data));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating program type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al crear el tipo de programa"));
        }
    }

    @Operation(summary = "Listar todos los tipos de programa activos")
    @GetMapping
    @PreAuthorize("hasAuthority('PROGRAM_TYPE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<ProgramTypeDictResponseDto>>> findAll() {
        try {
            List<ProgramTypeDictResponseDto> data = service.findAll();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error listing program types: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al listar los tipos de programa"));
        }
    }

    @Operation(summary = "Obtener un tipo de programa por su ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PROGRAM_TYPE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ProgramTypeDictResponseDto>> findById(@PathVariable UUID id) {
        try {
            ProgramTypeDictResponseDto data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding program type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar el tipo de programa"));
        }
    }

    @Operation(summary = "Obtener un tipo de programa por su código")
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('PROGRAM_TYPE:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ProgramTypeDictResponseDto>> findByCode(@PathVariable String code) {
        try {
            ProgramTypeDictResponseDto data = service.findByCode(code);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding program type by code: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar el tipo de programa"));
        }
    }

    @Operation(summary = "Actualizar un tipo de programa existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROGRAM_TYPE:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ProgramTypeDictResponseDto>> update(
            @PathVariable UUID id, @Valid @RequestBody ProgramTypeDictUpdateDto request) {
        try {
            ProgramTypeDictResponseDto data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Tipo de programa actualizado exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating program type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al actualizar el tipo de programa"));
        }
    }

    @Operation(summary = "Eliminar un tipo de programa (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROGRAM_TYPE:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<ProgramTypeDictResponseDto>> delete(@PathVariable UUID id) {
        try {
            ProgramTypeDictResponseDto data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Tipo de programa eliminado exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting program type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al eliminar el tipo de programa"));
        }
    }
}

