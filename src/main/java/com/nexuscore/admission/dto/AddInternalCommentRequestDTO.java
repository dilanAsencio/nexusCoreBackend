package com.nexuscore.admission.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddInternalCommentRequestDTO {
    @NotBlank
    private String comment;
}