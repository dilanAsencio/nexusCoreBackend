package com.nexuscore.payment.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentFeeResponseDto {

    private UUID admissionId;
    private String studentName;
    private String gradeName;
    private Integer academicYear;

    private EnrollmentFeeInfo enrollmentFee;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrollmentFeeInfo {
        private BigDecimal amount;
        private String currency;
        private String conceptName;
        private LocalDate paymentDeadline;
        private Boolean isVigente;
        private Long daysRemaining;
    }
}