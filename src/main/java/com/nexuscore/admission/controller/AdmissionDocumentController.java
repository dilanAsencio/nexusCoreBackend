package com.nexuscore.admission.controller;

import com.nexuscore.admission.dto.DeleteDocumentResponseDTO;
import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.admission.service.AdmissionDocumentService;
import com.nexuscore.common.dto.DocumentUploadResponseDTO;
import com.nexuscore.common.dto.GenericResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/parent/admission-applications")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Admission documents", description = "Operaciones relacionadas con la gestión de documentos en solicitudes de admisión")
public class AdmissionDocumentController {

    private final AdmissionDocumentService admissionDocumentService;

    @Operation(
            summary = "Subir documento de admisión",
            description = "Permite subir un documento de admisión asociado a una solicitud existente. El documento se almacena en el filesystem del servidor y se asocia automáticamente al usuario autenticado.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Documento subido correctamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AdmissionDocument.class))),
                    @ApiResponse(responseCode = "400", description = "Datos inválidos o archivo no permitido", content = @Content),
                    @ApiResponse(responseCode = "403", description = "No autorizado para subir documentos"),
                    @ApiResponse(responseCode = "404", description = "Solicitud o tipo de documento no encontrados"),
                    @ApiResponse(responseCode = "500", description = "Error interno al subir documento")
            }
    )
    @PostMapping(value = "/{applicationId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @PreAuthorize("hasAuthority('ADMISSION_DOCUMENT:UPLOAD')")
    public ResponseEntity<GenericResponse<DocumentUploadResponseDTO>> uploadAdmissionDocument(
            @Parameter(description = "ID de la solicitud de admisión", required = true)
            @PathVariable UUID applicationId,

            @Parameter(description = "Tipo de documento asociado (ID de catálogo)", required = true)
            @RequestParam("documentTypeId") @NotNull UUID documentTypeId,

            @Parameter(description = "Archivo a subir", required = true)
            @RequestPart("file") @NotNull MultipartFile file
    ) {
        try {
            DocumentUploadResponseDTO savedDoc = admissionDocumentService.uploadDocument(applicationId, file, documentTypeId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GenericResponse.success("Documento subido correctamente", savedDoc));

        } catch (EntityNotFoundException | IllegalArgumentException e) {
            log.warn("Error de entidad o validación: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error("Entidad no encontrada: " + e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al subir documento: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("No autorizado para subir documentos"));

        } catch (IOException e) {
            log.error("Error al guardar el archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al guardar el archivo en el servidor"));

        } catch (Exception e) {
            log.error("Error inesperado al subir documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error inesperado al subir documento"));
        }
    }

    @Operation(
            summary = "Eliminar documento de una solicitud de admisión",
            description = "Permite a un padre autenticado eliminar un documento que haya subido. Solo es posible si la solicitud es suya",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Documento eliminado exitosamente",
                            content = @Content(schema = @Schema(implementation = DeleteDocumentResponseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Estado de solicitud no válido", content = @Content),
                    @ApiResponse(responseCode = "403", description = "No autorizado para eliminar este documento", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Solicitud o documento no encontrado", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @DeleteMapping("/{applicationId}/documents/{documentId}")
    public ResponseEntity<GenericResponse<DeleteDocumentResponseDTO>> deleteDocument(
            @Parameter(description = "ID de la solicitud de admisión", required = true)
            @PathVariable UUID applicationId,

            @Parameter(description = "ID del documento a eliminar", required = true)
            @PathVariable UUID documentId
    ) {
        try {
            DeleteDocumentResponseDTO response = admissionDocumentService.deleteDocument(applicationId, documentId);
            return ResponseEntity.ok(GenericResponse.success("Documento eliminado exitosamente", response));

        } catch (ResponseStatusException e) {
            log.warn("Error al eliminar documento ({}): {}", e.getStatusCode(), e.getReason());
            return ResponseEntity
                    .status(e.getStatusCode())
                    .body(GenericResponse.error(e.getReason()));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada al eliminar documento: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error("No se encontró la entidad solicitada"));

        } catch (IllegalStateException e) {
            log.warn("Estado no válido para eliminación: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado al eliminar documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error inesperado al eliminar documento"));
        }
    }
}
