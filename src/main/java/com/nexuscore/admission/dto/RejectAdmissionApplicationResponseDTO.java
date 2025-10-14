package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RejectAdmissionApplicationResponseDTO {
    private UUID applicationId;
    private String applicationNumber;
    private String status;
    private UUID rejectedBy;
    private OffsetDateTime rejectedAt;
    private Boolean emailSent;
    private String message;
}
