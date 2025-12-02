package com.nexuscore.admission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO para solicitar información adicional al padre de familia
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-XX
 */
@Data
public class RequestAdditionalInfoRequestDTO {

    @NotBlank(message = "El mensaje es obligatorio")
    @Size(max = 2000, message = "El mensaje no puede exceder 2000 caracteres")
    private String message;
}

