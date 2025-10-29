package com.nexuscore.payment.dto;

import com.nexuscore.payment.model.PaymentConcept;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
public class PaymentConceptResponseDTO {

    private String id;
    private String name;
    private Integer academicYear;
    private String paymentPurpose;
    private String paymentFrom;
    private String paymentUntil;
    private boolean isActive;
    private String createdBy;
    private OffsetDateTime createdAt;
    private List<PaymentConceptAmountResponseDTO> amounts;

    public static PaymentConceptResponseDTO fromEntity(PaymentConcept concept) {
        return PaymentConceptResponseDTO.builder()
                .id(concept.getId().toString())
                .name(concept.getName())
                .academicYear(concept.getAcademicYear())
                .paymentPurpose(concept.getPaymentPurpose().getName())
                .paymentFrom(concept.getPaymentFrom().toString())
                .paymentUntil(concept.getPaymentUntil().toString())
                .isActive(concept.isActive())
                .createdBy(concept.getCreatedBy().getFullName())
                .createdAt(concept.getCreatedAt())
                .amounts(concept.getAmounts().stream()
                        .map(PaymentConceptAmountResponseDTO::fromEntity)
                        .collect(Collectors.toList()))
                .build();
    }
}