package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreRegistrationStatsDTO {
    private long total;
    private long pending;
    private long underReview;
    private long approved;
    private long rejected;
}
