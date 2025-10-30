package com.nexuscore.payment.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.payment.dto.EnrollmentFeeResponseDto;
import com.nexuscore.payment.service.EnrollmentFeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments/enrollment-fee")
@RequiredArgsConstructor
@Tag(name = "Enrollments fees",  description = "Endpoints para la obtener las matriculas y pagos por proceso")
public class EnrollmentFeeController {

    private final EnrollmentFeeService enrollmentFeeService;

    @Operation(
            summary = "Obtener monto de matrícula para un estudiante admitido",
            description = """
                    Retorna el valor que debe pagar un estudiante admitido según el concepto de pago activo y vigente
                    del año académico correspondiente.  
                    Requiere autenticación JWT de tipo **PADRE** o **ADMIN**.
                    """,
            parameters = {
                    @Parameter(name = "admissionId", description = "UUID de la admisión", required = true),
                    @Parameter(name = "academicYear", description = "Año académico (opcional, por defecto el actual)")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Consulta exitosa",
                            content = @Content(schema = @Schema(implementation = EnrollmentFeeResponseDto.class))),
                    @ApiResponse(responseCode = "400", description = "El concepto no está vigente", content = @Content),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content),
                    @ApiResponse(responseCode = "404", description = "No encontrado (admisión, concepto o monto)", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @GetMapping("/enrollment-fee")
    public ResponseEntity<GenericResponse<EnrollmentFeeResponseDto>> getEnrollmentFee(
            @RequestParam UUID admissionId,
            @RequestParam(required = false) Integer academicYear
    ) {
        try {
            EnrollmentFeeResponseDto response = enrollmentFeeService.getEnrollmentFee(admissionId, academicYear);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", response));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada: {}", e.getMessage());
            return ResponseEntity.status(404).body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(403).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de matrícula", e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }
}