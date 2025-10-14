package com.nexuscore.admission.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternalCommentResponseDTO {
    private UUID commentId;
    private UUID applicationId;
    private UUID userId;
    private String userName;
    private String comment;
    private OffsetDateTime createdAt;
    private Boolean canEdit;
    private OffsetDateTime editUntil;
}