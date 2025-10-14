package com.nexuscore.admission.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RejectAdmissionApplicationRequestDTO {

    @NotNull(message = "El motivo de rechazo es obligatorio")
    private String reason;

    private String comments;

    private Boolean sendEmail = true;
}
