package com.nexuscore.admission.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveAdmissionApplicationResponseDTO {
    private UUID applicationId;
    private String applicationNumber;
    private String status;
    private UUID approvedBy;
    private OffsetDateTime approvedAt;
    private Boolean emailSent;
    private String message;
}