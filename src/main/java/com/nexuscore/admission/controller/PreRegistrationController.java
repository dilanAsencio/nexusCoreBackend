package com.nexuscore.admission.controller;

import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.service.PreRegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admissions/pre-registrations")
@RequiredArgsConstructor
@Tag(name = "Pre-Registrations", description = "Gestión de pre-registros")
public class PreRegistrationController {

    private final PreRegistrationService service;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('VIEW_PRE_REGISTRATIONS')")
    @Operation(summary = "Listar preregistros con filtros y paginación")
    public Page<PreRegistrationSummaryDTO> listPreRegistrations(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID campusId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS Z") OffsetDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS Z") OffsetDateTime dateTo,
            Pageable pageable
    ) {
        return service.getPreRegistrations(status, campusId, dateFrom, dateTo, pageable);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('VIEW_PRE_REGISTRATIONS')")
    @Operation(summary = "Obtener detalle de un preregistro por id")
    public PreRegistrationDetailDTO getPreRegistration(@PathVariable UUID id) {
        return service.getPreRegistrationDetail(id);
    }

    @PostMapping(value = "/search", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('VIEW_PRE_REGISTRATIONS')")
    @Operation(summary = "Búsqueda avanzada de preregistros")
    public List<PreRegistrationSummaryDTO> searchPreRegistrations(@RequestBody SearchCriteriaDTO criteria) {
        return service.searchPreRegistrations(criteria);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('REJECT_PRE_REGISTRATIONS')")
    @Operation(summary = "Rechazar un preregistro")
    public PreRegistrationDTO reject(@PathVariable UUID id, @RequestBody RejectionDTO dto) {
        return service.rejectPreRegistration(id, dto);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('APPROVE_PRE_REGISTRATIONS')")
    @Operation(summary = "Aprobar un preregistro")
    public PreRegistrationDTO approve(@PathVariable UUID id, @RequestBody ApprovalDTO dto) {
        return service.approvePreRegistration(id, dto);
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAuthority('REVIEW_PRE_REGISTRATIONS')")
    @Operation(summary = "Marcar preregistro en revisión")
    public PreRegistrationDTO review(@PathVariable UUID id, @RequestBody ReviewDTO dto) {
        return service.reviewPreRegistration(id, dto);
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAuthority('VIEW_PRE_REGISTRATIONS')")
    @Operation(summary = "Obtener historial de estados")
    public List<StatusHistoryDTO> history(@PathVariable UUID id) {
        return service.getStatusHistory(id);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('VIEW_PRE_REGISTRATIONS')")
    @Operation(summary = "Obtener estadísticas de preregistros")
    public PreRegistrationStatsDTO stats(
            @RequestParam(required = false) UUID campusId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS Z") OffsetDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS Z") OffsetDateTime dateTo
    ) {
        return service.getStats(campusId, dateFrom, dateTo);
    }
}
