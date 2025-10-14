package com.nexuscore.admission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionApplicationResponseDTO {
    private String applicationId;
    private String applicationNumber;
    private String status;
    private String processName;
    private AspirantDTO aspirant;
    private ParentDTO parent;
    private CampusDTO campus;
    private GradeDTO grade;
    private Integer completionPercentage;
    private Integer documentsUploaded;
    private Integer documentsRequired;
    private OffsetDateTime createdAt;
    private OffsetDateTime lastActivity;
}
