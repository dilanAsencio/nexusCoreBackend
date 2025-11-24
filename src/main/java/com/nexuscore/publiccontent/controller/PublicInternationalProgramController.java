package com.nexuscore.publiccontent.controller;

import com.nexuscore.academic.dto.international.InternationalProgramPublicDto;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.academic.service.InternationalProgramService;
import com.nexuscore.common.exception.ApiResponse;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Public controller for international programs.
 * Provides unauthenticated access to publicly visible international programs.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@RestController
@RequestMapping("/api/public/campuses")
@RequiredArgsConstructor
@Tag(name = "Public International Programs", description = "API pública para programas internacionales")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PublicInternationalProgramController {

    private final InternationalProgramService internationalProgramService;
    private final CampusRepository campusRepository;

    @Operation(
            summary = "Listar programas internacionales de un campus",
            description = "Obtiene la lista de programas internacionales públicamente visibles de un campus. " +
                         "No requiere autenticación. Solo muestra programas con is_visible_public = true y is_active = true, " +
                         "ordenados por display_order ascendente."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Programas internacionales obtenidos exitosamente",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Campus no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
    })
    @GetMapping("/{campusId}/international-programs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPublicInternationalPrograms(
            @Parameter(description = "ID del campus", required = true)
            @PathVariable UUID campusId) {
        
        log.debug("Getting public international programs for campus: {}", campusId);

        // Get tenantId from campus
        UUID tenantId = campusRepository.findById(campusId)
                .map(campus -> campus.getTenantId())
                .orElseThrow(() -> {
                    log.warn("Campus not found with ID: {}", campusId);
                    return new ResourceNotFoundException("Campus", campusId.toString(), ErrorCode.CAMPUS_002);
                });
        
        List<InternationalProgramPublicDto> programs = 
                internationalProgramService.findPublicProgramsByCampus(campusId, tenantId);

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("programs", programs);

        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(responseData)
                .message("Programas internacionales obtenidos exitosamente")
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(15)))
                .body(response);
    }
}

