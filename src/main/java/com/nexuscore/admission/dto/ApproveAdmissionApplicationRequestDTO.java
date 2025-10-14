package com.nexuscore.admission.dto;

import lombok.Data;

@Data
public class ApproveAdmissionApplicationRequestDTO {
    private String comments;
    private Boolean sendEmail;
    private String nextSteps;
}
