package com.nexuscore.admission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RejectionDTO {
    @NotBlank
    @Size(min = 20, message = "La razón debe tener mínimo 20 caracteres")
    private String reason;

    private String comments;
}
