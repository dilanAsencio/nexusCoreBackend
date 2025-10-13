package com.nexuscore.admission.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionProcessStatusUpdateRequestDTO {
    private String status;
    private String reason;
}