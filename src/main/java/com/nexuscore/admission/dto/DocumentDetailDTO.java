package com.nexuscore.admission.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DocumentDetailDTO {
    private UUID documentId;
    private String name;
    private UUID documentTypeId;
    private String description;
    private String status;
    private String fileName;
    private String fileUrl;
    private OffsetDateTime uploadedAt;
    private Boolean isRequired;
}