package com.nexuscore.payment.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentConceptListResponseDto {

    private UUID id;
    private String name;
    private Integer academicYear;
    private LocalDate paymentFrom;
    private LocalDate paymentUntil;
    private Boolean isActive;
    private Boolean isVigente;
    private UUID statusId;
    private String statusName;
    private UUID paymentPurposeId;
    private String paymentPurposeName;
    private String amount;
    private String currency;
    private UUID gradeId;
    private String gradeName;
    private UUID campusId;
    private String campusName;
    private UUID campusBranchId;
    private String campusBranchName;
//    private Integer gradesCount;
//    private AmountRangeDto amountsRange;
    private OffsetDateTime createdAt;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AmountRangeDto {
        private BigDecimal min;
        private BigDecimal max;
        private String currency;
    }
}