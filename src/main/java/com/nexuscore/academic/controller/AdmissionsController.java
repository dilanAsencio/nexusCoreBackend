package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.response.CampusGradesResponseDto;
import com.nexuscore.academic.service.AdmissionsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for admissions module operations.
 * <p>
 * Provides endpoints for the admissions process, including:
 * </p>
 * <ul>
 * <li>Querying available grades by campus</li>
 * <li>Campus capacity and availability information</li>
 * <li>Academic structure for pre-registration</li>
 * </ul>
 * <p>
 * All endpoints require authentication and appropriate admissions permissions.
 * Operations are tenant-aware and automatically filtered by the authenticated
 * user's tenant context.
 * </p>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/admissions")
@Tag(name = "Admissions API", description = "Endpoints for admissions module operations")
@Validated
@RequiredArgsConstructor
public class AdmissionsController {

    private final AdmissionsService admissionsService;

    /**
     * Get available grades organized by academic levels for a specific campus.
     * <p>
     * This endpoint is used in the admissions process to display available
     * grades for a selected campus. Returns grades organized hierarchically
     * by academic levels, with availability information if configured.
     * </p>
     * <p>
     * Only returns active grades and levels. Results are tenant-aware and
     * filtered by the authenticated user's tenant.
     * </p>
     *
     * @param campusId UUID of the campus to query
     * @return ResponseEntity with campus grades information or 404 if not found
     */
    @Operation(summary = "Get grades by campus for admissions", description = "Retrieves all active grades organized by academic levels for a specific campus. "
            +
            "Used in the admissions pre-registration flow to display available grades. " +
            "Requires authentication and admissions permissions.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved grades for the campus"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User does not have admissions permissions"),
            @ApiResponse(responseCode = "404", description = "Campus not found or does not belong to user's tenant")
    })
    @GetMapping("/campuses/{campusId}/grades")
    @PreAuthorize("hasAnyAuthority('ADMISSION_PROCESS:READ', 'VIEW_PRE_REGISTRATIONS', 'REVIEW_PRE_REGISTRATIONS')")
    public ResponseEntity<CampusGradesResponseDto> getGradesByCampus(
            @Parameter(description = "UUID of the campus to query", required = true) @PathVariable @NotNull UUID campusId) {
        log.debug("Getting grades for campus: {}", campusId);

        CampusGradesResponseDto grades = admissionsService.getGradesByCampus(campusId);

        log.info("Retrieved {} levels with grades for campus: {}",
                grades.getLevels().size(), campusId);

        return ResponseEntity.ok(grades);
    }
}
