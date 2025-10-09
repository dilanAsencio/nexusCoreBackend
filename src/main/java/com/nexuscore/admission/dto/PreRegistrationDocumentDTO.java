package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreRegistrationDocumentDTO {
    private UUID id;
    private String documentTypeCode;
    private String documentTypeName;
    private String fileName;
    private String fileUrl;
    private Boolean isVerified;
    private OffsetDateTime uploadedAt;
}
