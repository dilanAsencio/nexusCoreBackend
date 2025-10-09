package com.nexuscore.admission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Schema(description = "Detalle de preregistro")
public class PreRegistrationDetailDTO {
    private UUID id;
    private String parentName;
    private String parentDocument;
    private String parentEmail;
    private String parentPhone;
    private String campusName;
    private String statusCode;
    private OffsetDateTime createdAt;
    private List<DocumentDTO> documents;
    private List<StatusHistoryDTO> history;
    private String rejectionReason;
    private OffsetDateTime submittedAt;
}