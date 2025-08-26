package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.AcademicLevelCreateDto;
import com.nexuscore.academic.dto.AcademicLevelResponseDto;
import com.nexuscore.academic.dto.AcademicLevelUpdateDto;
import com.nexuscore.academic.dto.AcademicLevelStatisticsDto;
import com.nexuscore.academic.service.AcademicLevelService;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for academic level management
 * 
 * Provides REST endpoints for creating, reading, updating, and deleting
 * academic levels with proper validation and authorization.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@RestController
@RequestMapping("/api/v1/academic-levels")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Academic Levels", description = "API for managing academic levels")
public class AcademicLevelController {

    private final AcademicLevelService academicLevelService;

    /**
     * Creates a new academic level
     * 
     * @param createDto DTO containing academic level data
     * @return Created academic level response
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_CREATE')")
    @Operation(
        summary = "Create Academic Level",
        description = "Creates a new academic level for a specific campus branch"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Academic level created successfully",
            content = @Content(schema = @Schema(implementation = AcademicLevelResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input data",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicLevelResponseDto> createAcademicLevel(
            @Valid @RequestBody AcademicLevelCreateDto createDto) {
        
        log.info("Creating academic level: {}", createDto.getName());
        AcademicLevelResponseDto response = academicLevelService.createAcademicLevel(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Gets all academic levels with pagination
     * 
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @param sort Sort field (default: "levelOrder")
     * @param direction Sort direction (default: "ASC")
     * @return Page of academic level responses
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Get All Academic Levels",
        description = "Retrieves all academic levels for the current tenant with pagination"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic levels retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Page<AcademicLevelResponseDto>> getAllAcademicLevels(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "levelOrder") String sort,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "ASC") String direction) {
        
        log.debug("Getting all academic levels - page: {}, size: {}, sort: {}, direction: {}", page, size, sort, direction);
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<AcademicLevelResponseDto> response = academicLevelService.findAllAcademicLevels(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets academic levels for a specific campus branch
     * 
     * @param campusBranchId Campus branch ID
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @param sort Sort field (default: "levelOrder")
     * @param direction Sort direction (default: "ASC")
     * @return Page of academic level responses
     */
    @GetMapping("/campus-branch/{campusBranchId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Get Academic Levels by Campus Branch",
        description = "Retrieves all academic levels for a specific campus branch"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic levels retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Page<AcademicLevelResponseDto>> getAcademicLevelsByCampusBranch(
            @Parameter(description = "Campus branch ID") @PathVariable UUID campusBranchId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "levelOrder") String sort,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "ASC") String direction) {
        
        log.debug("Getting academic levels for campus branch: {} - page: {}, size: {}, sort: {}, direction: {}", 
                 campusBranchId, page, size, sort, direction);
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<AcademicLevelResponseDto> response = academicLevelService.findAcademicLevelsByCampusBranch(campusBranchId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets all active academic levels for a campus branch as a list
     * 
     * @param campusBranchId Campus branch ID
     * @return List of academic level responses
     */
    @GetMapping("/campus-branch/{campusBranchId}/active")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Get Active Academic Levels by Campus Branch",
        description = "Retrieves all active academic levels for a specific campus branch as a list"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Active academic levels retrieved successfully",
            content = @Content(schema = @Schema(implementation = List.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<List<AcademicLevelResponseDto>> getActiveAcademicLevelsByCampusBranch(
            @Parameter(description = "Campus branch ID") @PathVariable UUID campusBranchId) {
        
        log.debug("Getting active academic levels for campus branch: {}", campusBranchId);
        
        List<AcademicLevelResponseDto> response = academicLevelService.findActiveAcademicLevelsByCampusBranch(campusBranchId);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets a specific academic level by ID
     * 
     * @param id Academic level ID
     * @return Academic level response
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Get Academic Level by ID",
        description = "Retrieves a specific academic level by its ID"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic level retrieved successfully",
            content = @Content(schema = @Schema(implementation = AcademicLevelResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic level not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicLevelResponseDto> getAcademicLevelById(
            @Parameter(description = "Academic level ID") @PathVariable UUID id) {
        
        log.debug("Getting academic level by ID: {}", id);
        
        AcademicLevelResponseDto response = academicLevelService.findAcademicLevelById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets a specific academic level by ID and campus branch
     * 
     * @param id Academic level ID
     * @param campusBranchId Campus branch ID
     * @return Academic level response
     */
    @GetMapping("/{id}/campus-branch/{campusBranchId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Get Academic Level by ID and Campus Branch",
        description = "Retrieves a specific academic level by its ID within a specific campus branch"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic level retrieved successfully",
            content = @Content(schema = @Schema(implementation = AcademicLevelResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic level not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicLevelResponseDto> getAcademicLevelByIdAndCampusBranch(
            @Parameter(description = "Academic level ID") @PathVariable UUID id,
            @Parameter(description = "Campus branch ID") @PathVariable UUID campusBranchId) {
        
        log.debug("Getting academic level by ID: {} and campus branch: {}", id, campusBranchId);
        
        AcademicLevelResponseDto response = academicLevelService.findAcademicLevelByIdAndCampusBranch(id, campusBranchId);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches academic levels by name or code
     * 
     * @param search Search term
     * @param campusBranchId Optional campus branch ID to filter by
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @return Page of academic level responses
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Search Academic Levels",
        description = "Searches academic levels by name or code with optional campus branch filtering"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Search results retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Page<AcademicLevelResponseDto>> searchAcademicLevels(
            @Parameter(description = "Search term") @RequestParam String search,
            @Parameter(description = "Optional campus branch ID to filter by") @RequestParam(required = false) UUID campusBranchId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Searching academic levels with term: '{}' for campus branch: {} - page: {}, size: {}", 
                 search, campusBranchId, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "levelOrder"));
        Page<AcademicLevelResponseDto> response = academicLevelService.searchAcademicLevels(search, campusBranchId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches academic levels by periodo academico
     * 
     * @param periodoAcademico Periodo academico to search for
     * @param campusBranchId Optional campus branch ID to filter by
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @return Page of academic level responses
     */
    @GetMapping("/search/periodo-academico")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Search Academic Levels by Periodo Academico",
        description = "Searches academic levels by periodo academico with optional campus branch filtering"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Search results retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Page<AcademicLevelResponseDto>> searchAcademicLevelsByPeriodoAcademico(
            @Parameter(description = "Periodo academico to search for") @RequestParam String periodoAcademico,
            @Parameter(description = "Optional campus branch ID to filter by") @RequestParam(required = false) UUID campusBranchId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Searching academic levels by periodo academico: '{}' for campus branch: {} - page: {}, size: {}", 
                 periodoAcademico, campusBranchId, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "levelOrder"));
        Page<AcademicLevelResponseDto> response = academicLevelService.searchAcademicLevelsByPeriodoAcademico(periodoAcademico, campusBranchId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing academic level
     * 
     * @param id Academic level ID
     * @param updateDto DTO containing update data
     * @return Updated academic level response
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_UPDATE')")
    @Operation(
        summary = "Update Academic Level",
        description = "Updates an existing academic level with validation for duplicates"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic level updated successfully",
            content = @Content(schema = @Schema(implementation = AcademicLevelResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input data or duplicate code/grade order",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic level not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicLevelResponseDto> updateAcademicLevel(
            @Parameter(description = "Academic level ID") @PathVariable UUID id,
            @Valid @RequestBody AcademicLevelUpdateDto updateDto) {
        
        log.info("Updating academic level with ID: {}", id);
        AcademicLevelResponseDto response = academicLevelService.updateAcademicLevel(id, updateDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an academic level (soft delete)
     * 
     * @param id Academic level ID
     * @return Success response
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_DELETE')")
    @Operation(
        summary = "Delete Academic Level",
        description = "Soft deletes an academic level after validating constraints"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic level deleted successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Cannot delete academic level with dependencies",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic level not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse> deleteAcademicLevel(
            @Parameter(description = "Academic level ID") @PathVariable UUID id) {
        
        log.info("Deleting academic level with ID: {}", id);
        academicLevelService.deleteAcademicLevel(id);
        
        ApiResponse response = ApiResponse.builder()
                .success(true)
                .message("Academic level deleted successfully")
                .build();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Gets academic level statistics
     * 
     * @return Academic level statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_READ')")
    @Operation(
        summary = "Get Academic Level Statistics",
        description = "Retrieves comprehensive statistics about academic levels"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = AcademicLevelStatisticsDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicLevelStatisticsDto> getAcademicLevelStatistics() {
        log.debug("Getting academic level statistics");
        
        AcademicLevelStatisticsDto statistics = academicLevelService.getAcademicLevelStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * Gets the form schema for academic level creation
     * 
     * @return Form schema object
     */
    @GetMapping("/form-schema")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_LEVEL_CREATE')")
    @Operation(
        summary = "Get Form Schema",
        description = "Retrieves the form schema for academic level creation"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Form schema retrieved successfully",
            content = @Content(schema = @Schema(implementation = Object.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Object> getFormSchema() {
        log.debug("Getting form schema for academic level creation");
        
        Object schema = academicLevelService.getFormSchema();
        return ResponseEntity.ok(schema);
    }
}
