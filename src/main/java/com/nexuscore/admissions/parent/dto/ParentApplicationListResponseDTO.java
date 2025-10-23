package com.nexuscore.admissions.parent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for listing admission applications in parent view.
 * Contains summary information for each application.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentApplicationListResponseDTO {

    private UUID admissionProcessId;

    private UUID applicationId;
    
    private String applicationNumber;
    
    private String status;
    
    private String statusLabel;
    
    private String processName;
    
    private String aspirantName;
    
    private String campusName;
    
    private String gradeName;
    
    private Integer academicYear;
    
    private Integer completionPercentage;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private LocalDateTime submittedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private LocalDateTime lastActivity;
}
