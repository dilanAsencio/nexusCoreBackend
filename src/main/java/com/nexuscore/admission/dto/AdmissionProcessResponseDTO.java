package com.nexuscore.admission.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionProcessResponseDTO {
    private UUID admissionProcessId;
    private String name;
    private String status;
    private Integer academicYear;
    private String startDate;
    private String endDate;
    private OffsetDateTime createdAt;
    private UUID createdBy;
}