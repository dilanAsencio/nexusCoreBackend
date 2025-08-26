package com.nexuscore.payment.service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.common.IdentificationRequest;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.payment.PaymentCreateRequest;
import com.mercadopago.client.payment.PaymentPayerRequest;
import com.mercadopago.resources.payment.Payment;
import com.nexuscore.payment.config.PaymentConfig;
import com.nexuscore.payment.domain.PaymentRequest;
import com.nexuscore.payment.model.PaymentEntity;
import com.nexuscore.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
public class PaymentService {

    private final PaymentConfig paymentConfig;
    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentConfig paymentConfig, PaymentRepository paymentRepository) {
        this.paymentConfig = paymentConfig;
        this.paymentRepository = paymentRepository;
    }

    public Payment processPayment(PaymentRequest request) throws Exception {
        String paisUsuario = request.getPayer().getAddress().getCountry();
        String tipoId = request.getPayer().getIdentification().getType();

        // Validar tipo de identificación
        Map<String, Set<String>> tiposPorPais = PaymentConfig.TIPOS_IDENTIFICACION_POR_PAIS;
        if (!tiposPorPais.getOrDefault(paisUsuario, Set.of()).contains(tipoId)) {
            throw new IllegalArgumentException("Tipo de identificación inválido para país " + paisUsuario);
        }

        // Obtener Access Token
        String accessToken = paymentConfig.getAccessTokenPorPais().get(paisUsuario);
        if (accessToken == null) {
            throw new IllegalArgumentException("País no soportado: " + paisUsuario);
        }
        MercadoPagoConfig.setAccessToken(accessToken);

        // Construir request para MP
        PaymentCreateRequest paymentCreateRequest = PaymentCreateRequest.builder()
                .transactionAmount(request.getTransactionAmount())
                .token(request.getToken())
                .description(request.getDescription())
                .installments(request.getInstallments())
                .paymentMethodId(request.getPaymentMethodId())
                .payer(
                        PaymentPayerRequest.builder()
                                .email(request.getPayer().getEmail())
                                .firstName(request.getPayer().getFirstName())
                                .lastName(request.getPayer().getLastName())
                                .identification(
                                        IdentificationRequest.builder()
                                                .type(tipoId)
                                                .number(request.getPayer().getIdentification().getNumber())
                                                .build())
                                .build())
                .build();

        // Ejecutar pago en MP
        PaymentClient client = new PaymentClient();
        Payment mpPayment = client.create(paymentCreateRequest);

        // Guardar en BD
        PaymentEntity entity = PaymentEntity.builder()
                .mpPaymentId(String.valueOf(mpPayment.getId()))
                .transactionAmount(mpPayment.getTransactionAmount())
                .currency(mpPayment.getCurrencyId())
                .status(mpPayment.getStatus())
                .description(mpPayment.getDescription())
                .paymentMethodId(mpPayment.getPaymentMethodId())
                .installments(mpPayment.getInstallments())
                .payerEmail(mpPayment.getPayer().getEmail())
                .payerFirstName(mpPayment.getPayer().getFirstName())
                .payerLastName(mpPayment.getPayer().getLastName())
                .payerIdentificationType(mpPayment.getPayer().getIdentification().getType())
                .payerIdentificationNumber(mpPayment.getPayer().getIdentification().getNumber())
                .payerCountry(paisUsuario)
                .mpCreationDate(mpPayment.getDateCreated() != null ? mpPayment.getDateCreated().toLocalDateTime() : null)
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(entity);

        return mpPayment;
    }
}