package com.nexuscore.admission.dto;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class StatusHistoryDTO {
    private String status;
    private String reason;
    private String performedBy;
    private OffsetDateTime timestamp;
}