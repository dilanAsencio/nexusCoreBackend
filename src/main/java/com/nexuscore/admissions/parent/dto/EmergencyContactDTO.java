package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que contiene la información del contacto de emergencia del aspirante.
 * <p>
 * Este DTO almacena los datos de una persona que puede ser contactada
 * en caso de emergencia relacionada con el aspirante. Todos los campos
 * son opcionales pero deben cumplir formato si se proporcionan.
 * </p>
 * 
 * @author NexusCore Team
 * @version 1.0
 * @since 2024-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información del contacto de emergencia del aspirante")
public class EmergencyContactDTO {
    
    @Size(max = 200, message = "El nombre completo no puede exceder 200 caracteres")
    @Schema(
        description = "Nombre completo del contacto de emergencia",
        example = "Ana María García López"
    )
    private String fullName;
    
    @Schema(
        description = "Relación del contacto de emergencia con el aspirante",
        example = "Tía"
    )
    private String relationship;
    
    @Pattern(
        regexp = "^\\+?[1-9]\\d{1,14}$",
        message = "El teléfono debe tener formato internacional válido (ej: +57 300 555 7890)"
    )
    @Schema(
        description = "Número de teléfono del contacto de emergencia en formato internacional",
        example = "+57 310 555 1234"
    )
    private String phone;
}
