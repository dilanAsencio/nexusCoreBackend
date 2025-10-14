package com.nexuscore.admission.dto;

import lombok.*;
import java.time.OffsetDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StatusHistoryDetailDTO {
    private String status;
    private String changedBy;
    private OffsetDateTime changedAt;
    private String comments;
}