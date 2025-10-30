package com.nexuscore.admission.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionProcessRequestDTO {
    private String name;
    private String description;
    private Integer academicYear;
    private String startDate;
    private String endDate;
    
    /**
     * List of campus branch IDs (sedes) for this admission process.
     * Each ID should be a valid UUID string representing a campus branch.
     */
    private List<String> campusBranches;
    
    private List<String> grades;
    private List<RequiredDocumentRequestDTO> requiredDocuments;
    private boolean requiresInterview;
    private boolean requiresEvaluation;
    private Integer maxApplications;
    private NotificationSettingsRequestDTO notificationSettings;
}
