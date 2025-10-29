package com.nexuscore.admission.dto;


import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentConceptAmountRequestDTO {

    @NotNull(message = "El grado es obligatorio")
    private UUID gradeId;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal amount;

    @NotBlank(message = "La moneda es obligatoria")
    @Pattern(regexp = "COP", message = "Solo se permite la moneda 'COP'")
    private String currency;
}