package com.nexuscore.admission.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdmissionApplicationDetailResponseDTO {
    private UUID applicationId;
    private String applicationNumber;
    private String status;
    private ProcessDTO process;
    private CampusDTO campus;
    private AdmissionApplicationResponseDTO.CampusBranchDTO campusBranch;
    private GradeDTO grade;
    private Integer yearRequested;
    private AspirantDetailDTO aspirant;
    private ParentDetailDTO parent;
    private EmergencyContactDTO emergencyContact;
    private String specialConditions;
    private String howDidYouKnow;
    private String observations;
    private List<DocumentDetailDTO> documents;
    private List<StatusHistoryDetailDTO> statusHistory;
    private List<InternalCommentDTO> internalComments;
    private Integer completionPercentage;
    private Boolean acceptedTerms;
    private Boolean acceptedDataProcessing;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime submittedAt;
}
