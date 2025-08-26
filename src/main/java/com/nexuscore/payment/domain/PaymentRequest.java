package com.nexuscore.payment.domain;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {
    private BigDecimal transactionAmount;
    private String token; // Card token generado en el frontend
    private String description;
    private Integer installments;
    private String paymentMethodId;
    private Payer payer;

    @Data
    public static class Payer {
        private String email;
        private String firstName;
        private String lastName;
        private Identification identification;
        private Address address;
    }

    @Data
    public static class Identification {
        private String type;
        private String number;
    }

    @Data
    public static class Address {
        private String country; // Código ISO del país seleccionado en frontend
    }
}