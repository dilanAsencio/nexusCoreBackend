package com.nexuscore.admission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Solicitud para crear o actualizar un tipo de documento")
public class DocumentTypeRequestDTO {

    @Schema(description = "Código del tipo de documento (único por tenant)", example = "BIRTH_CERTIFICATE")
    @NotBlank(message = "El código es obligatorio")
    @Size(max = 50, message = "El código no puede superar los 50 caracteres")
    private String code;

    @Schema(description = "Nombre del tipo de documento", example = "Certificado de nacimiento")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    private String name;

    @Schema(description = "Descripción del tipo de documento", example = "Documento oficial requerido para la admisión")
    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String description;

    @Schema(description = "Indica si el documento es obligatorio", example = "true")
    @NotNull(message = "Debe indicar si el documento es requerido")
    private Boolean isRequired;

    @Schema(description = "Identificador del estado asociado", example = "e1b7d9a0-7c3b-4ef9-bd3b-56b8d9fba23f")
    @NotNull(message = "El estado es obligatorio")
    private UUID statusId;
}