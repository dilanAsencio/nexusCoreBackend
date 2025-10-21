package com.nexuscore.admissions.parent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de respuesta para el envío de solicitud de admisión por parte de padres.
 * 
 * Este DTO se utiliza cuando un padre completa y envía una solicitud de admisión
 * para su hijo. Contiene información de confirmación sobre el envío exitoso de
 * la solicitud, incluyendo el ID generado, número de solicitud, estado actual
 * y detalles sobre la notificación por email.
 * 
 * @author Sistema de Admisiones
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta tras enviar una solicitud de admisión")
public class SubmitAdmissionApplicationResponseDTO {

    /**
     * Identificador único de la solicitud de admisión generada.
     * Este UUID se utiliza para referenciar la solicitud en operaciones posteriores.
     */
    @Schema(
        description = "ID único de la solicitud enviada",
        example = "123e4567-e89b-12d3-a456-426614174000"
    )
    private UUID applicationId;

    /**
     * Número único y legible de la solicitud de admisión.
     * Sigue el formato ADM-YYYY-XXX donde YYYY es el año y XXX es un número secuencial.
     * Este número es utilizado para identificación fácil por parte de padres y administradores.
     */
    @Schema(
        description = "Número único de la solicitud",
        example = "ADM-2025-045"
    )
    private String applicationNumber;

    /**
     * Estado actual de la solicitud después del envío.
     * Siempre será "SUBMITTED" cuando se envía exitosamente una solicitud.
     */
    @Schema(
        description = "Estado de la solicitud tras el envío",
        example = "SUBMITTED",
        allowableValues = {"SUBMITTED"}
    )
    private String status;

    /**
     * Fecha y hora exacta en que se envió la solicitud de admisión.
     * Se registra en formato ISO-8601 para consistencia con el sistema.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(
        description = "Fecha y hora del envío de la solicitud",
        example = "2024-10-20T12:00:00"
    )
    private LocalDateTime submittedAt;

    /**
     * Mensaje de confirmación personalizado para el padre.
     * Proporciona información sobre el siguiente paso del proceso y tiempos estimados.
     */
    @Schema(
        description = "Mensaje de confirmación para el padre",
        example = "Solicitud enviada exitosamente. Recibirá una respuesta en un plazo de 5 días hábiles."
    )
    private String message;

    /**
     * Indica si se envió exitosamente el email de confirmación al padre.
     * Útil para verificar que el padre recibió la notificación del envío.
     */
    @Schema(
        description = "Indica si se envió el email de confirmación",
        example = "true"
    )
    private Boolean emailSent;
}
