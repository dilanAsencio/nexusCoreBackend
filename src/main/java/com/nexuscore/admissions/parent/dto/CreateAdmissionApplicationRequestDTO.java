package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request para crear una nueva solicitud de admisión con datos básicos del estudiante")
public class CreateAdmissionApplicationRequestDTO {

    @NotNull(message = "El ID del proceso de admisión es obligatorio")
    @Schema(
        description = "ID del proceso de admisión al que se está aplicando",
        example = "550e8400-e29b-41d4-a716-446655440000",
        required = true
    )
    private UUID admissionProcessId;

    @NotNull(message = "El ID del campus es obligatorio")
    @Schema(
        description = "ID del campus/sede donde se realizará la admisión",
        example = "660e8400-e29b-41d4-a716-446655440001",
        required = true
    )
    private UUID campusId;

    @NotNull(message = "El ID del grado es obligatorio")
    @Schema(
        description = "ID del grado al que está aplicando el estudiante",
        example = "770e8400-e29b-41d4-a716-446655440002",
        required = true
    )
    private UUID gradeId;

    // ==================== INFORMACIÓN BÁSICA DEL ESTUDIANTE ====================
    
    @NotBlank(message = "El nombre del aspirante es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Schema(
        description = "Nombre(s) del estudiante aspirante",
        example = "Daniel José",
        required = true
    )
    private String aspirantFirstName;

    @NotBlank(message = "El apellido del aspirante es obligatorio")
    @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
    @Schema(
        description = "Apellido(s) del estudiante aspirante",
        example = "García Méndez",
        required = true
    )
    private String aspirantLastName;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
    @Schema(
        description = "Fecha de nacimiento del aspirante",
        example = "2015-05-15",
        required = true
    )
    private LocalDate aspirantDateOfBirth;

    @NotNull(message = "El año académico solicitado es obligatorio")
    @Min(value = 2024, message = "El año académico debe ser 2024 o posterior")
    @Max(value = 2100, message = "El año académico no puede ser mayor a 2100")
    @Schema(
        description = "Año académico para el cual se solicita admisión",
        example = "2025",
        required = true
    )
    private Integer yearRequested;

    // ==================== INFORMACIÓN ADICIONAL ====================
    
    @Size(max = 500, message = "Los comentarios no pueden exceder 500 caracteres")
    @Schema(
        description = "Comentarios u observaciones iniciales del padre",
        example = "Mi hijo tiene mucho interés en su programa de ciencias",
        required = false
    )
    private String comments;
}
