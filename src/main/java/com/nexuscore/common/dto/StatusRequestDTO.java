package com.nexuscore.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Schema(description = "Solicitud para crear o actualizar un estado del sistema")
public class StatusRequestDTO {

    @Schema(description = "Código único del estado", example = "ACTIVE")
    @NotBlank(message = "El código es obligatorio")
    @Size(max = 50, message = "El código no puede superar los 50 caracteres")
    private String code;

    @Schema(description = "Nombre legible del estado", example = "Activo")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String name;

    @Schema(description = "Descripción del estado", example = "Indica que el registro está activo")
    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String description;
}