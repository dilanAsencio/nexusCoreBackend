package com.nexuscore.payment.dto;

import com.nexuscore.payment.model.PaymentConceptAmount;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PaymentConceptAmountResponseDTO {

    private String gradeName;
    private BigDecimal amount;
    private String currency;

    public static PaymentConceptAmountResponseDTO fromEntity(PaymentConceptAmount entity) {
        return PaymentConceptAmountResponseDTO.builder()
                .gradeName(entity.getGrade().getName())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .build();
    }
}