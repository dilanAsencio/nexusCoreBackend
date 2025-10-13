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
    private List<String> campuses;
    private List<String> grades;
    private List<RequiredDocumentRequestDTO> requiredDocuments;
    private boolean requiresInterview;
    private boolean requiresEvaluation;
    private Integer maxApplications;
    private NotificationSettingsRequestDTO notificationSettings;
}
