package com.nexuscore.common.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class DocumentUploadResponseDTO {

    private UUID documentId;
    private UUID applicationId;
    private String documentType;
    private String fileName;
    private Long fileSize;
    private String fileUrl;
    private OffsetDateTime uploadedAt;
    private String status;
}