package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeleteDocumentResponseDTO {
    private String message;
    private UUID applicationId;
    private UUID documentId;
    private int completionPercentage;
}