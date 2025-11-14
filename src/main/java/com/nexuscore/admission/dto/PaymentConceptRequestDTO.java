package com.nexuscore.admission.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentConceptRequestDTO {

    @NotBlank
    @Size(max = 200)
    private String name;

    @Min(value = 2024)
    private Integer academicYear;

    @NotNull
    private UUID paymentPurposeId;

    @NotNull
    private LocalDate paymentFrom;

    @NotNull
    private LocalDate paymentUntil;

    @NotNull(message = "El colegio es obligatorio")
    private UUID campusId;

    @NotNull(message = "La sede  es obligatorio")
    private UUID campusBranchId;

    @NotNull
    @Size(min = 1, message = "Debe configurar al menos un grado")
    @Valid
    private List<PaymentConceptAmountRequestDTO> amounts;

    private boolean isActive = true;
}