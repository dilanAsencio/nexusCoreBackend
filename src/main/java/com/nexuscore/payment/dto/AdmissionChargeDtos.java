package com.nexuscore.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class AdmissionChargeDtos {

    /**
     * DTO para la creación de un nuevo Cargo de Admisión.
     */
    @Data
    @Builder
    public static class AdmissionChargeRequestDto {

        @NotNull(message = "El ID de la aplicación de admisión no puede ser nulo.")
        private UUID admissionApplicationId;

        @NotNull(message = "El ID del monto del concepto de pago no puede ser nulo.")
        private UUID paymentConceptAmountId;
    }

    /**
     * DTO para listar los cargos de admisión (vista de Padres).
     * Este DTO coincide con tu JSON de respuesta.
     */
    @Data
    @Builder
    public static class ParentPaymentConceptDto {

        private UUID id;
        private String studentName;

        private UUID campusId;
        private String campusName;
        private UUID campusBranchId;
        private String campusBranchName;
        private UUID gradeId;
        private String gradeName;

        private LocalDate paymentFrom;
        private LocalDate paymentUntil;

        private UUID statusId;
        private String statusName;

        private UUID paymentPurposeId;
        private String paymentPurposeName;
        private BigDecimal amount;

        private UUID paymentConceptId;
        private String paymentConceptName;

        private OffsetDateTime createdAt;
    }
}