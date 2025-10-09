package com.nexuscore.admission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
public class StatusHistoryDTO {
    private String status;
    private String reason;
    private String performedBy;
    private OffsetDateTime timestamp;
}