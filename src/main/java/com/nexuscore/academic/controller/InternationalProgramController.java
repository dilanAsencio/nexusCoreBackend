package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.international.InternationalProgramBatchCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramResponseDto;
import com.nexuscore.academic.dto.international.InternationalProgramStatisticsDto;
import com.nexuscore.academic.dto.international.InternationalProgramUpdateDto;
import com.nexuscore.academic.service.InternationalProgramService;
import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.exception.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for managing international programs (Admin API).
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/international-programs")
@RequiredArgsConstructor
@Tag(name = "International Programs", description = "Gestión de programas internacionales")
public class InternationalProgramController {

    private final InternationalProgramService service;

    @Operation(
            summary = "Crear un nuevo programa internacional",
            description = "Crea un nuevo programa internacional para un campus"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Programa internacional creado exitosamente",
                    content = @Content(schema = @Schema(implementation = InternationalProgramResponseDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "No autorizado",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
    })
    @PostMapping
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramResponseDto>> createInternationalProgram(
            @Valid @RequestBody InternationalProgramCreateDto createDto) {
        
        log.info("Creating international program: {}", createDto.getProgramName());
        InternationalProgramResponseDto response = service.createInternationalProgram(createDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GenericResponse.success("Programa internacional creado exitosamente", response));
    }

    @Operation(
            summary = "Listar programas internacionales",
            description = "Obtiene una lista paginada de programas internacionales con filtros opcionales"
    )
    @GetMapping
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<Page<InternationalProgramResponseDto>>> listInternationalPrograms(
            @Parameter(description = "Filtrar por ID de campus")
            @RequestParam(required = false) UUID campusId,
            @Parameter(description = "Filtrar por ID de tipo de programa")
            @RequestParam(required = false) UUID programTypeId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("Listing international programs - campusId: {}, programTypeId: {}", campusId, programTypeId);
        Page<InternationalProgramResponseDto> response = service.findAllInternationalPrograms(
                pageable, campusId, programTypeId);
        return ResponseEntity.ok(GenericResponse.success("Programas internacionales obtenidos exitosamente", response));
    }

    @Operation(
            summary = "Obtener programa internacional por ID",
            description = "Obtiene los detalles de un programa internacional específico"
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramResponseDto>> getInternationalProgramById(
            @Parameter(description = "ID del programa internacional")
            @PathVariable UUID id) {
        
        log.debug("Getting international program by ID: {}", id);
        InternationalProgramResponseDto response = service.findInternationalProgramById(id);
        return ResponseEntity.ok(GenericResponse.success("Programa internacional obtenido exitosamente", response));
    }

    @Operation(
            summary = "Actualizar programa internacional",
            description = "Actualiza un programa internacional existente"
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramResponseDto>> updateInternationalProgram(
            @Parameter(description = "ID del programa internacional")
            @PathVariable UUID id,
            @Valid @RequestBody InternationalProgramUpdateDto updateDto) {
        
        log.info("Updating international program: {}", id);
        InternationalProgramResponseDto response = service.updateInternationalProgram(id, updateDto);
        return ResponseEntity.ok(GenericResponse.success("Programa internacional actualizado exitosamente", response));
    }

    @Operation(
            summary = "Eliminar programa internacional",
            description = "Elimina un programa internacional (soft delete)"
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<Void>> deleteInternationalProgram(
            @Parameter(description = "ID del programa internacional")
            @PathVariable UUID id) {
        
        log.info("Deleting international program: {}", id);
        service.deleteInternationalProgram(id);
        return ResponseEntity.ok(GenericResponse.success("Programa internacional eliminado exitosamente", null));
    }

    @Operation(
            summary = "Crear múltiples programas internacionales",
            description = "Crea múltiples programas internacionales para un campus (usado en wizard de campus)"
    )
    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<InternationalProgramResponseDto>>> batchCreateInternationalPrograms(
            @Valid @RequestBody InternationalProgramBatchCreateDto batchDto) {
        
        log.info("Batch creating {} programs for campus: {}", 
                batchDto.getPrograms().size(), batchDto.getCampusId());
        List<InternationalProgramResponseDto> response = service.batchCreateInternationalPrograms(batchDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GenericResponse.success("Programas internacionales creados exitosamente", response));
    }

    @Operation(
            summary = "Obtener estadísticas de programas internacionales",
            description = "Obtiene estadísticas sobre los programas internacionales del tenant"
    )
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramStatisticsDto>> getInternationalProgramStatistics() {
        log.debug("Getting international program statistics");
        InternationalProgramStatisticsDto response = service.getInternationalProgramStatistics();
        return ResponseEntity.ok(GenericResponse.success("Estadísticas obtenidas exitosamente", response));
    }
}

