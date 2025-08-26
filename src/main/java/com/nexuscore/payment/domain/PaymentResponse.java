package com.nexuscore.payment.domain;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Respuesta de un pago procesado por MercadoPago")
public class PaymentResponse {

    @Schema(description = "ID único de la transacción en MercadoPago", example = "123456789")
    private Long id;

    @Schema(description = "Monto de la transacción", example = "150.75")
    private BigDecimal transactionAmount;

    @Schema(description = "Código de la moneda", example = "COP")
    private String currencyId;

    @Schema(description = "Estado del pago", example = "approved")
    private String status;

    @Schema(description = "Descripción de la compra", example = "Compra de producto XYZ")
    private String description;

    @Schema(description = "Método de pago utilizado", example = "visa")
    private String paymentMethodId;

    @Schema(description = "Cantidad de cuotas", example = "3")
    private Integer installments;

    @Schema(description = "Datos del pagador")
    private PayerDTO payer;

    @Schema(description = "Fecha de creación en MercadoPago", example = "2025-08-15T14:35:21")
    private LocalDateTime mpCreationDate;

    @Schema(description = "Fecha de registro en nuestro sistema", example = "2025-08-15T14:35:23")
    private LocalDateTime createdAt;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Schema(description = "Datos del pagador")
    public static class PayerDTO {
        @Schema(description = "Correo del pagador", example = "cliente@example.com")
        private String email;

        @Schema(description = "Nombre del pagador", example = "Juan")
        private String firstName;

        @Schema(description = "Apellido del pagador", example = "Pérez")
        private String lastName;

        @Schema(description = "Identificación del pagador")
        private IdentificationDTO identification;

        @Schema(description = "País del pagador", example = "COL")
        private String country;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Schema(description = "Documento de identificación del pagador")
    public static class IdentificationDTO {
        @Schema(description = "Tipo de documento", example = "CC")
        private String type;

        @Schema(description = "Número de documento", example = "1234567890")
        private String number;
    }
}