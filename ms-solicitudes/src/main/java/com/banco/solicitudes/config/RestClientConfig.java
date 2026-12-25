package com.banco.solicitudes.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Configuración del RestClient hacia el microservicio de productos:
 * timeout máximo de espera y propagación del correlationId.
 */
@Configuration
public class RestClientConfig {

    public static final String PRODUCTOS_REST_CLIENT = "productosRestClient";

    @Value("${productos.service.url}")
    private String productosUrl;

    @Value("${productos.service.timeout-ms:3000}")
    private long timeoutMs;

    @Bean(name = PRODUCTOS_REST_CLIENT)
    public RestClient productosRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));

        return RestClient.builder()
                .baseUrl(productosUrl)
                .requestFactory(factory)
                .requestInterceptor((request, body, execution) -> {
                    String correlationId = org.slf4j.MDC.get(CorrelationIdFilter.MDC_KEY);
                    if (correlationId != null) {
                        request.getHeaders().add(CorrelationIdFilter.HEADER, correlationId);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
