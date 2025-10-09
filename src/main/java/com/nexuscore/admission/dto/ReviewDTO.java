package com.nexuscore.admission.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDTO {
    @NotBlank(message = "status es obligatorio y debe ser 'under_review'")
    private String status;

    private String comments;
}
