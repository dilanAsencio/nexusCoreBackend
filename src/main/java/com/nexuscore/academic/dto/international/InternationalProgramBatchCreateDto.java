package com.nexuscore.academic.dto.international;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * DTO for batch creating multiple international programs.
 * Used in the campus wizard for adding multiple programs at once.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para crear múltiples programas internacionales")
public class InternationalProgramBatchCreateDto {

    @Schema(description = "ID del campus al que se agregarán los programas", 
            example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotEmpty(message = "El ID del campus es obligatorio")
    private UUID campusId;

    @Schema(description = "Lista de programas internacionales a crear", required = true)
    @NotEmpty(message = "Debe proporcionar al menos un programa")
    @Valid
    private List<InternationalProgramCreateDto> programs;
}

