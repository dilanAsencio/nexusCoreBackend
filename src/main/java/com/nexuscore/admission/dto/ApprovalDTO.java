package com.nexuscore.admission.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalDTO {
    private String comments;

    @NotBlank(message = "assignedGrade es obligatorio")
    private String assignedGrade;
}
