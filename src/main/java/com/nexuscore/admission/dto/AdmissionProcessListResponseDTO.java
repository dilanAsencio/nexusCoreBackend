package com.nexuscore.admission.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionProcessListResponseDTO {

    private UUID admissionProcessId;
    private String name;
    private String status;
    private Integer academicYear;
    private Date startDate;
    private Date endDate;
    private Long applicationsCount;
    private Long pending;
    private Long underReview;
    private Long approved;
    private Long rejected;
    private Long inProgress;
    private OffsetDateTime createdAt;
}