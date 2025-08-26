package com.nexuscore.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Set;

@Configuration
public class PaymentConfig {

    public static final Map<String, Set<String>> TIPOS_IDENTIFICACION_POR_PAIS = Map.of(
            "COL", Set.of("CC", "NIT", "CE"),
            "BRA", Set.of("CPF", "CNPJ"),
            "ARG", Set.of("DNI", "CUIT"),
            "MEX", Set.of("CURP", "RFC")
    );

    // Se leen desde application.properties
    @Value("${mp.token.colombia}")
    private String tokenColombia;

    @Value("${mp.token.brasil}")
    private String tokenBrasil;

    @Value("${mp.token.mexico}")
    private String tokenMexico;

    @Value("${mp.token.argentina}")
    private String tokenArgentina;

    public Map<String, String> getAccessTokenPorPais() {
        return Map.of(
                "COL", tokenColombia,
                "BRA", tokenBrasil,
                "MEX", tokenMexico,
                "ARG", tokenArgentina
        );
    }
}