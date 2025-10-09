package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreRegistrationReviewDTO {
    private UUID id;
    private UUID reviewerId;
    private String reviewerName;
    private String comments;
    private Integer rating;
    private OffsetDateTime createdAt;
}
