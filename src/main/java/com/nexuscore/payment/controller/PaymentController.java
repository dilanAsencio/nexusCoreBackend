package com.nexuscore.payment.controller;

import com.mercadopago.resources.payment.Payment;
import com.nexuscore.payment.domain.PaymentRequest;
import com.nexuscore.payment.domain.PaymentResponse;
import com.nexuscore.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador REST encargado de procesar pagos a través de la pasarela de Mercado Pago.
 * Expone un endpoint para recibir la solicitud de pago, validarla y ejecutarla
 * utilizando el SDK oficial de Mercado Pago.
 */
@Slf4j
@RestController
@RequestMapping("/process_payment")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Endpoints para el procesamiento de pagos y gestión de transacciones")
@CrossOrigin(origins = { "http://localhost:3000", "https://*.nexuscore.com" })
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Procesa un pago utilizando los datos enviados por el cliente y retorna el resultado.
     *
     * @param request Objeto {@link PaymentRequest} con la información necesaria para el pago.
     * @return Respuesta HTTP con el resultado del pago.
     */
    @PostMapping
    @Operation(
            summary = "Procesar pago",
            description = "Recibe los datos de pago desde el frontend, los envía a MercadoPago y retorna la respuesta del pago."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pago procesado exitosamente",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida",
                    content = @Content(schema = @Schema(example = "{ \"error\": \"Datos de tarjeta inválidos\" }"))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno al procesar el pago",
                    content = @Content(schema = @Schema(example = "{ \"error\": \"Error al procesar pago\", \"details\": \"Timeout de conexión\" }"))
            )
    })
    public ResponseEntity<?> processPayment(@RequestBody PaymentRequest request) {
        try {
            log.info("Iniciando procesamiento de pago para el cliente: {}", request.getPayer().getEmail());
            Payment payment = paymentService.processPayment(request);
            log.info("Pago procesado exitosamente. ID de transacción: {}", payment.getId());
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación en el pago: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno al procesar pago", e);
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al procesar pago", "details", e.getMessage()));
        }
    }
}