package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.AcademicGradeCreateDto;
import com.nexuscore.academic.dto.AcademicGradeResponseDto;
import com.nexuscore.academic.dto.AcademicGradeUpdateDto;
import com.nexuscore.academic.dto.AcademicGradeStatisticsDto;
import com.nexuscore.academic.dto.EnrollmentStatusUpdateDto;
import com.nexuscore.academic.dto.GradeCapacityDto;
import com.nexuscore.academic.service.AcademicGradeService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/academic-grades")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Academic Grades", description = "API for managing academic grades")
public class AcademicGradeController {

    private final AcademicGradeService academicGradeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_CREATE')")
    @Operation(
        summary = "Create Academic Grade",
        description = "Creates a new academic grade for a specific academic level"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Academic grade created successfully",
            content = @Content(schema = @Schema(implementation = AcademicGradeResponseDto.class))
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
    public ResponseEntity<AcademicGradeResponseDto> createAcademicGrade(
            @Valid @RequestBody AcademicGradeCreateDto createDto) {
        
        log.info("Creating academic grade: {}", createDto.getName());
        AcademicGradeResponseDto response = academicGradeService.createAcademicGrade(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Get All Academic Grades",
        description = "Retrieves all academic grades for the current tenant with pagination"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic grades retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Page<AcademicGradeResponseDto>> getAllAcademicGrades(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "gradeOrder") String sort,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "ASC") String direction) {
        
        log.debug("Getting all academic grades - page: {}, size: {}, sort: {}, direction: {}", page, size, sort, direction);
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<AcademicGradeResponseDto> response = academicGradeService.findAllAcademicGrades(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/level/{academicLevelId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Get Academic Grades by Academic Level",
        description = "Retrieves all academic grades for a specific academic level"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic grades retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Page<AcademicGradeResponseDto>> getAcademicGradesByLevel(
            @Parameter(description = "Academic level ID") @PathVariable UUID academicLevelId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "gradeOrder") String sort,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "ASC") String direction) {
        
        log.debug("Getting academic grades for academic level: {} - page: {}, size: {}, sort: {}, direction: {}", 
                 academicLevelId, page, size, sort, direction);
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<AcademicGradeResponseDto> response = academicGradeService.findAcademicGradesByLevel(academicLevelId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/level/{academicLevelId}/active")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Get Active Academic Grades by Academic Level",
        description = "Retrieves all active academic grades for a specific academic level as a list"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Active academic grades retrieved successfully",
            content = @Content(schema = @Schema(implementation = List.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<List<AcademicGradeResponseDto>> getActiveAcademicGradesByLevel(
            @Parameter(description = "Academic level ID") @PathVariable UUID academicLevelId) {
        
        log.debug("Getting active academic grades for academic level: {}", academicLevelId);
        
        List<AcademicGradeResponseDto> response = academicGradeService.findActiveAcademicGradesByLevel(academicLevelId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Get Academic Grade by ID",
        description = "Retrieves a specific academic grade by its ID"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic grade retrieved successfully",
            content = @Content(schema = @Schema(implementation = AcademicGradeResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic grade not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicGradeResponseDto> getAcademicGradeById(
            @Parameter(description = "Academic grade ID") @PathVariable UUID id) {
        
        log.debug("Getting academic grade by ID: {}", id);
        
        AcademicGradeResponseDto response = academicGradeService.findAcademicGradeById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Search Academic Grades",
        description = "Searches academic grades by name or code with optional academic level filtering"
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
    public ResponseEntity<Page<AcademicGradeResponseDto>> searchAcademicGrades(
            @Parameter(description = "Search term") @RequestParam String search,
            @Parameter(description = "Optional academic level ID to filter by") @RequestParam(required = false) UUID academicLevelId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Searching academic grades with term: '{}' for academic level: {} - page: {}, size: {}", 
                 search, academicLevelId, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "gradeOrder"));
        Page<AcademicGradeResponseDto> response = academicGradeService.searchAcademicGrades(search, academicLevelId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches academic grades by price range
     * 
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @param academicLevelId Optional academic level ID to filter by
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @return Page of academic grade responses
     */
    @GetMapping("/search/price-range")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Search Academic Grades by Price Range",
        description = "Searches academic grades within a price range with optional academic level filtering"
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
    public ResponseEntity<Page<AcademicGradeResponseDto>> searchAcademicGradesByPriceRange(
            @Parameter(description = "Minimum price") @RequestParam BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam BigDecimal maxPrice,
            @Parameter(description = "Optional academic level ID to filter by") @RequestParam(required = false) UUID academicLevelId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Searching academic grades by price range: {} - {} for academic level: {} - page: {}, size: {}", 
                 minPrice, maxPrice, academicLevelId, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "valor"));
        Page<AcademicGradeResponseDto> response = academicGradeService.searchAcademicGradesByPriceRange(minPrice, maxPrice, academicLevelId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches academic grades with prices above a certain amount
     * 
     * @param minPrice Minimum price
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @return Page of academic grade responses
     */
    @GetMapping("/search/min-price")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Search Academic Grades by Minimum Price",
        description = "Searches academic grades with prices above a certain amount"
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
    public ResponseEntity<Page<AcademicGradeResponseDto>> searchAcademicGradesByMinPrice(
            @Parameter(description = "Minimum price") @RequestParam BigDecimal minPrice,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Searching academic grades with minimum price: {} - page: {}, size: {}", minPrice, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "valor"));
        Page<AcademicGradeResponseDto> response = academicGradeService.searchAcademicGradesByMinPrice(minPrice, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches academic grades with prices below a certain amount
     * 
     * @param maxPrice Maximum price
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @return Page of academic grade responses
     */
    @GetMapping("/search/max-price")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Search Academic Grades by Maximum Price",
        description = "Searches academic grades with prices below a certain amount"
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
    public ResponseEntity<Page<AcademicGradeResponseDto>> searchAcademicGradesByMaxPrice(
            @Parameter(description = "Maximum price") @RequestParam BigDecimal maxPrice,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Searching academic grades with maximum price: {} - page: {}, size: {}", maxPrice, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "valor"));
        Page<AcademicGradeResponseDto> response = academicGradeService.searchAcademicGradesByMaxPrice(maxPrice, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/form-schema")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_CREATE')")
    @Operation(
        summary = "Get Form Schema",
        description = "Retrieves the form schema for academic grade creation"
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
        log.debug("Getting form schema for academic grade creation");
        
        Object schema = academicGradeService.getFormSchema();
        return ResponseEntity.ok(schema);
    }

    // ==========================================
    // UPDATE ENDPOINTS
    // ==========================================

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_UPDATE')")
    @Operation(
        summary = "Update Academic Grade",
        description = "Updates an existing academic grade"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Academic grade updated successfully",
            content = @Content(schema = @Schema(implementation = AcademicGradeResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic grade not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input data or duplicate values",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicGradeResponseDto> updateAcademicGrade(
            @Parameter(description = "Academic grade ID") @PathVariable UUID id,
            @Valid @RequestBody AcademicGradeUpdateDto updateDto) {
        
        log.info("Updating academic grade with ID: {}", id);
        AcademicGradeResponseDto response = academicGradeService.updateAcademicGrade(id, updateDto);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/enrollment-status")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_UPDATE')")
    @Operation(
        summary = "Update Enrollment Status",
        description = "Updates the enrollment status for an academic grade"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Enrollment status updated successfully",
            content = @Content(schema = @Schema(implementation = AcademicGradeResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic grade not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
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
    public ResponseEntity<AcademicGradeResponseDto> updateEnrollmentStatus(
            @Parameter(description = "Academic grade ID") @PathVariable UUID id,
            @Valid @RequestBody EnrollmentStatusUpdateDto enrollmentDto) {
        
        log.info("Updating enrollment status for academic grade with ID: {}", id);
        AcademicGradeResponseDto response = academicGradeService.updateEnrollmentStatus(id, enrollmentDto);
        return ResponseEntity.ok(response);
    }

    // ==========================================
    // DELETE ENDPOINTS
    // ==========================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_DELETE')")
    @Operation(
        summary = "Delete Academic Grade",
        description = "Deletes an academic grade (soft delete)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "204",
            description = "Academic grade deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic grade not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Cannot delete grade with enrolled students",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<Void> deleteAcademicGrade(
            @Parameter(description = "Academic grade ID") @PathVariable UUID id) {
        
        log.info("Deleting academic grade with ID: {}", id);
        academicGradeService.deleteAcademicGrade(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // STATISTICS AND CAPACITY ENDPOINTS
    // ==========================================

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Get Academic Grade Statistics",
        description = "Retrieves comprehensive statistics about academic grades"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = AcademicGradeStatisticsDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<AcademicGradeStatisticsDto> getAcademicGradeStatistics() {
        log.debug("Getting academic grade statistics");
        
        AcademicGradeStatisticsDto statistics = academicGradeService.getAcademicGradeStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/{id}/capacity")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ACADEMIC_GRADE_READ')")
    @Operation(
        summary = "Get Grade Capacity",
        description = "Retrieves capacity information for a specific academic grade"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Capacity information retrieved successfully",
            content = @Content(schema = @Schema(implementation = GradeCapacityDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Academic grade not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<GradeCapacityDto> getGradeCapacity(
            @Parameter(description = "Academic grade ID") @PathVariable UUID id) {
        
        log.debug("Getting capacity information for academic grade: {}", id);
        
        GradeCapacityDto capacity = academicGradeService.getGradeCapacity(id);
        return ResponseEntity.ok(capacity);
    }
}
