package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.response.CampusGradesResponseDto;
import com.nexuscore.academic.service.AdmissionsService;

import com.nexuscore.common.dto.GenericResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

    @Operation(
            summary = "Listar grados por sede académica",
            description = "Permite al administrador obtener todos los grados disponibles en una sede académica específica, junto con la cantidad de cupos disponibles por grado.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Grados obtenidos correctamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = CampusGradesResponseDto.GradeDto.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Grados obtenidos correctamente.",
                      "data": [
                        {
                          "gradeId": "b93f88d1-bc32-4c6b-9212-aba0234d9871",
                          "gradeName": "Grado 10°",
                          "gradeOrder": 10,
                          "availableSlots": 25
                        },
                        {
                          "gradeId": "c23a54f9-a8f1-4e4e-bc5a-839ac94b781a",
                          "gradeName": "Grado 11°",
                          "gradeOrder": 11,
                          "availableSlots": 20
                        }
                      ]
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Datos inválidos o sede no encontrada",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Sede académica no encontrada o no pertenece al tenant.",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No se encontraron grados activos para la sede indicada",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "No existen grados activos asociados a esta sede.",
                      "data": []
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Ocurrió un error inesperado al obtener los grados. Inténtelo nuevamente.",
                      "data": null
                    }
                    """)
                            )
                    )
            }
    )
    @GetMapping("/{campusBranchId}")
    @PreAuthorize("hasAnyAuthority('ADMISSION_PROCESS:READ', 'VIEW_PRE_REGISTRATIONS', 'REVIEW_PRE_REGISTRATIONS')")
    public ResponseEntity<GenericResponse<List<CampusGradesResponseDto.GradeDto>>> getGradesByBranch(
            @PathVariable UUID campusBranchId) {

        try {
            List<CampusGradesResponseDto.GradeDto> grades = admissionsService.getGradesByBranchId(campusBranchId);

            if (grades.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(GenericResponse.error("No existen grados activos asociados a esta sede."));
            }

            return ResponseEntity.ok(GenericResponse.success("Grados obtenidos correctamente.", grades));

        } catch (EntityNotFoundException e) {
            log.warn("Sede académica no encontrada: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error("Sede académica no encontrada o no pertenece al tenant."));

        } catch (Exception e) {
            log.error("Error inesperado al obtener grados por sede: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrió un error inesperado al obtener los grados. Inténtelo nuevamente."));
        }
    }
}
