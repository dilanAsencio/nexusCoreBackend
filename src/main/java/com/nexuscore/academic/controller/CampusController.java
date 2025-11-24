package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.CampusCreateDto;
import com.nexuscore.academic.dto.CampusUpdateDto;
import com.nexuscore.academic.dto.CampusResponseDto;
import com.nexuscore.academic.dto.international.InternationalProgramBatchCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramResponseDto;
import com.nexuscore.academic.service.CampusService;
import com.nexuscore.academic.service.InternationalProgramService;
import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.exception.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/campus")
@RequiredArgsConstructor
@Tag(name = "Campus Management", description = "Campus (College) management endpoints")
@CrossOrigin(origins = { "http://localhost:3000", "https://*.nexuscore.com" })
public class CampusController {

    private final CampusService campusService;
    private final InternationalProgramService internationalProgramService;

    @PostMapping
    @Operation(summary = "Create new campus", description = "Creates a new campus (college) with business validations")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Campus created successfully",
            content = @Content(schema = @Schema(implementation = CampusResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request format or validation errors"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", 
            description = "Campus code already exists for this tenant"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<CampusResponseDto>> createCampus(
            @Valid @RequestBody CampusCreateDto createDto,
            Authentication auth) {
        
        log.info("Creating new campus with code: {} by user: {}", createDto.getCode(), auth.getName());
        
        CampusResponseDto response = campusService.createCampus(createDto);
        
        log.info("Campus created successfully with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Campus created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List campuses", description = "Retrieves paginated list of campuses with optional filters")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Campuses retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Page<CampusResponseDto>>> listCampuses(
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "Filter by campus code") @RequestParam(required = false) String code,
            @Parameter(description = "Filter by campus name") @RequestParam(required = false) String name,
            @Parameter(description = "Filter by status") @RequestParam(required = false) String status,
            @Parameter(description = "Search text") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by territory ID") @RequestParam(required = false) UUID territoryId,
            @Parameter(description = "Filter by status ID") @RequestParam(required = false) UUID statusId,
            Authentication auth) {
        
        log.debug("Listing campuses for user: {} with filters - code: {}, name: {}, status: {}, search: {}, territoryId: {}, statusId: {}", 
                auth.getName(), code, name, status, search, territoryId, statusId);
        
        Page<CampusResponseDto> campuses = campusService.listCampuses(pageable, code, name, status, search, territoryId, statusId);
        
        return ResponseEntity.ok(ApiResponse.success("Campuses retrieved successfully", campuses));
    }

    @GetMapping("/{campusId}")
    @Operation(summary = "Get campus by ID", description = "Retrieves a specific campus by its ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Campus retrieved successfully",
            content = @Content(schema = @Schema(implementation = CampusResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<CampusResponseDto>> getCampusById(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            Authentication auth) {
        
        log.debug("Getting campus by ID: {} for user: {}", campusId, auth.getName());
        
        CampusResponseDto campus = campusService.getCampusById(campusId);
        
        return ResponseEntity.ok(ApiResponse.success("Campus retrieved successfully", campus));
    }

    @PutMapping("/{campusId}")
    @Operation(summary = "Update campus", description = "Updates basic data of an existing campus")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Campus updated successfully",
            content = @Content(schema = @Schema(implementation = CampusResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request format or validation errors"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", 
            description = "Campus code already exists for this tenant"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<CampusResponseDto>> updateCampus(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            @Valid @RequestBody CampusUpdateDto updateDto,
            Authentication auth) {
        
        log.info("Updating campus with ID: {} by user: {}", campusId, auth.getName());
        
        CampusResponseDto response = campusService.updateCampus(campusId, updateDto);
        
        log.info("Campus updated successfully with ID: {}", response.getId());
        return ResponseEntity.ok(ApiResponse.success("Campus updated successfully", response));
    }

    @DeleteMapping("/{campusId}")
    @Operation(summary = "Delete campus", description = "Soft-deletes a campus if no active dependencies exist")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Campus deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", 
            description = "Cannot delete campus with active dependencies"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteCampus(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            Authentication auth) {
        
        log.info("Deleting campus with ID: {} by user: {}", campusId, auth.getName());
        
        campusService.deleteCampus(campusId);
        
        log.info("Campus deleted successfully with ID: {}", campusId);
        return ResponseEntity.ok(ApiResponse.success("Campus deleted successfully", null));
    }

    @GetMapping("/form-schema")
    @Operation(summary = "Get campus form schema", description = "Returns the dynamic form schema for creating/editing campus including custom fields")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Form schema retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCampusFormSchema(Authentication auth) {
        
        log.debug("Getting campus form schema for user: {}", auth.getName());
        
        Map<String, Object> formSchema = campusService.getCampusFormSchema();
        
        return ResponseEntity.ok(ApiResponse.success("Form schema retrieved successfully", formSchema));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get campus statistics", description = "Returns general statistics about campuses for the current tenant")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Statistics retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCampusStatistics(Authentication auth) {
        
        log.debug("Getting campus statistics for user: {}", auth.getName());
        
        Map<String, Object> statistics = campusService.getCampusStatistics();
        
        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", statistics));
    }

    @GetMapping("/statistics/territories")
    @PreAuthorize("hasAuthority('STATISTICS:VIEW')")
    @Operation(summary = "Get campus statistics by territory", description = "Returns statistics about campuses and branches grouped by territory. Requires STATISTICS:VIEW permission.")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Statistics retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions - requires STATISTICS:VIEW"
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCampusStatisticsByTerritory(Authentication auth) {
        
        log.debug("Getting campus statistics by territory for user: {}", auth.getName());
        
        Map<String, Object> statistics = campusService.getCampusStatisticsByTerritory();
        
        return ResponseEntity.ok(ApiResponse.success("Territory statistics retrieved successfully", statistics));
    }

    @PostMapping("/{campusId}/international-programs/batch")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:CREATE') or hasRole('ADMIN')")
    @Operation(
            summary = "Agregar múltiples programas internacionales a un campus",
            description = "Endpoint para el Step 3 del wizard de creación de campus. Permite agregar múltiples programas internacionales en una sola petición."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Programas internacionales creados exitosamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Campus no encontrado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "No autorizado"
            )
    })
    public ResponseEntity<GenericResponse<java.util.List<InternationalProgramResponseDto>>> addInternationalProgramsToCampus(
            @Parameter(description = "ID del campus") @PathVariable UUID campusId,
            @Valid @RequestBody java.util.List<com.nexuscore.academic.dto.international.InternationalProgramCreateDto> programs,
            Authentication auth) {
        
        log.info("Adding {} international programs to campus {} by user: {}", 
                programs.size(), campusId, auth.getName());
        
        InternationalProgramBatchCreateDto batchDto = InternationalProgramBatchCreateDto.builder()
                .campusId(campusId)
                .programs(programs)
                .build();
        
        java.util.List<InternationalProgramResponseDto> response = 
                internationalProgramService.batchCreateInternationalPrograms(batchDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GenericResponse.success("Programas internacionales agregados exitosamente", response));
    }
}