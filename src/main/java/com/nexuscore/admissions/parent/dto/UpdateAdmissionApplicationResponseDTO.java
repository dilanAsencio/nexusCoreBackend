package com.nexuscore.admissions.parent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO de respuesta tras actualizar el formulario de admisión.
 * Muestra el estado actual de la solicitud, progreso y campos faltantes.
 * Usado por padres de familia para conocer el estado de su solicitud.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta tras actualizar el formulario de admisión")
public class UpdateAdmissionApplicationResponseDTO {
    
    @Schema(
        description = "ID único de la solicitud",
        example = "c389d4df-6dcc-4c62-9a8b-e3a1fd36534b"
    )
    private UUID applicationId;

    @Schema(
        description = "Número de solicitud legible",
        example = "ADM-2025-001"
    )
    private String applicationNumber;
    
    @Schema(
        description = "Estado actual de la solicitud",
        example = "DRAFT",
        allowableValues = {"DRAFT", "SUBMITTED", "PENDING_REVIEW", "IN_REVIEW", "APPROVED", "REJECTED", "CANCELLED"}
    )
    private String status;

    @Schema(
        description = "Etiqueta legible del estado actual",
        example = "Borrador"
    )
    private String statusLabel;
    
    @Schema(
        description = "Porcentaje de completitud del formulario",
        example = "75",
        minimum = "0",
        maximum = "100"
    )
    private Integer completionPercentage;

    @Builder.Default
    @Schema(
        description = "Lista de campos faltantes para completar la solicitud",
        example = "[\"emergencyContact.phone\", \"aspirant.gender\"]"
    )
    private List<String> missingFields = List.of();
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @Schema(
        description = "Fecha y hora de la última actualización",
        example = "2024-10-07T11:00:00Z"
    )
    private LocalDateTime updatedAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @Schema(
        description = "Fecha y hora de creación de la solicitud",
        example = "2024-10-07T10:30:00Z"
    )
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @Schema(
        description = "Fecha y hora de envío de la solicitud (solo si fue enviada)",
        example = "2024-10-07T12:00:00Z"
    )
    private LocalDateTime submittedAt;
    
    @Schema(
        description = "Indica si se puede seguir editando la solicitud",
        example = "true"
    )
    private Boolean canEdit;

    @Schema(
        description = "Indica si se puede enviar la solicitud",
        example = "false"
    )
    private Boolean canSubmit;

    @Schema(
        description = "Indica si se puede cancelar la solicitud",
        example = "true"
    )
    private Boolean canCancel;
    
    @Schema(
        description = "Mensaje de confirmación o información al usuario",
        example = "Formulario guardado exitosamente como borrador"
    )
    private String message;
}
