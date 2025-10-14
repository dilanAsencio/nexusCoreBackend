package com.nexuscore.admission.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InternalCommentDTO {
    private UUID commentId;
    private UUID userId;
    private String userName;
    private String comment;
    private OffsetDateTime createdAt;
}
