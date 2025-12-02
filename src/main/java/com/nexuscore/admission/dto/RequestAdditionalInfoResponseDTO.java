package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO de respuesta al solicitar información adicional
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-XX
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestAdditionalInfoResponseDTO {
    private UUID applicationId;
    private String applicationNumber;
    private String status;
    private String message;
    private OffsetDateTime requestedAt;
    private Boolean emailSent;
}

