package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para iniciar una nueva solicitud de admisión")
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

    @Schema(
        description = "Comentarios o información adicional del padre",
        example = "Mi hijo tiene experiencia previa en educación bilingüe"
    )
    private String comments;
}
