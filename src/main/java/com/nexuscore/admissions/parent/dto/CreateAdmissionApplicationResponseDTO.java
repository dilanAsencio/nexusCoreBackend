package com.nexuscore.admissions.parent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta tras iniciar una solicitud de admisión")
public class CreateAdmissionApplicationResponseDTO {

    @Schema(
        description = "ID único de la solicitud creada",
        example = "880e8400-e29b-41d4-a716-446655440003"
    )
    private UUID applicationId;

    @Schema(
        description = "Número de solicitud único y legible",
        example = "ADM-2025-045"
    )
    private String applicationNumber;

    @Schema(
        description = "Estado actual de la solicitud",
        example = "DRAFT",
        allowableValues = {"DRAFT", "SUBMITTED", "IN_REVIEW", "APPROVED", "REJECTED", "CANCELLED"}
    )
    private String status;

    @Schema(
        description = "Nombre del proceso de admisión",
        example = "Proceso de Admisión 2025"
    )
    private String processName;

    @Schema(
        description = "Nombre del campus seleccionado",
        example = "Campus Norte"
    )
    private String campusName;

    @Schema(
        description = "Nombre del grado seleccionado",
        example = "Grado 1° - Primaria"
    )
    private String gradeName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @Schema(
        description = "Fecha y hora de creación de la solicitud",
        example = "2024-10-07T10:30:00Z"
    )
    private LocalDateTime createdAt;

    @Schema(
        description = "Mensaje informativo para el usuario",
        example = "Solicitud iniciada. Por favor complete el formulario."
    )
    private String message;

    @Schema(
        description = "URL o ruta para continuar con el siguiente paso",
        example = "/admission-applications/880e8400-e29b-41d4-a716-446655440003/edit"
    )
    private String nextStepUrl;
}
