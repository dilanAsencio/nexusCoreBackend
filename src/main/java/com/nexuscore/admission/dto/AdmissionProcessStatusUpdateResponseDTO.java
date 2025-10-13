package com.nexuscore.admission.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionProcessStatusUpdateResponseDTO {
    private UUID admissionProcessId;
    private String previousStatus;
    private String currentStatus;
    private UUID changedBy;
    private OffsetDateTime changedAt;
    private String message;
}