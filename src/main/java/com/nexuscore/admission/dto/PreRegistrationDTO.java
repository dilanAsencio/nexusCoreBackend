package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class PreRegistrationDTO {
    private UUID id;
    private String statusCode;
    private String rejectionReason;
    private OffsetDateTime updatedAt;
}