package com.nexuscore.admission.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AdmissionProcessDetailResponseDTO {
    private UUID admissionProcessId;
    private String name;
    private String description;
    private String status;
    private Integer academicYear;
    private Object startDate;
    private Object endDate;
    private Boolean requiresInterview;
    private Boolean requiresEvaluation;
    private Integer maxApplications;
    private UUID campusId;
    private List<Map<String, Object>> campusesBranches;
    private List<Map<String, Object>> grades;
    private List<Map<String, Object>> requiredDocuments;
    private Map<String, Object> statistics;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}