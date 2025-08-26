package com.nexuscore.payment.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID que devuelve Mercado Pago
    @Column(name = "mp_payment_id", unique = true)
    private String mpPaymentId;

    // Monto de la transacción
    @Column(name = "transaction_amount", nullable = false)
    private BigDecimal transactionAmount;

    // Moneda
    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    // Estado del pago (approved, pending, rejected, etc.)
    @Column(name = "status", length = 50)
    private String status;

    // Descripción
    @Column(name = "description")
    private String description;

    // Método de pago (visa, mastercard, etc.)
    @Column(name = "payment_method_id")
    private String paymentMethodId;

    // Cantidad de cuotas
    @Column(name = "installments")
    private Integer installments;

    // Email del pagador
    @Column(name = "payer_email")
    private String payerEmail;

    // Nombre y apellido del pagador
    @Column(name = "payer_first_name")
    private String payerFirstName;

    @Column(name = "payer_last_name")
    private String payerLastName;

    // Tipo y número de documento
    @Column(name = "payer_identification_type")
    private String payerIdentificationType;

    @Column(name = "payer_identification_number")
    private String payerIdentificationNumber;

    // País del pagador
    @Column(name = "payer_country", length = 3)
    private String payerCountry;

    // Fecha/hora en que se creó el pago en Mercado Pago
    @Column(name = "mp_creation_date")
    private LocalDateTime mpCreationDate;

    // Fecha/hora en que se guardó el registro en la BD
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}