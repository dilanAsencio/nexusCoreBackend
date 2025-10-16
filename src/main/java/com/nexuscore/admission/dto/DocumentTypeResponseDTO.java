package com.nexuscore.admission.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class DocumentTypeResponseDTO {
    private UUID id;
    private UUID tenantId;
    private String code;
    private String name;
    private String description;
    private Boolean isRequired;
    private String statusName;
    private OffsetDateTime createdAt;
    private String createdBy;
    private OffsetDateTime updatedAt;
    private String updatedBy;
}