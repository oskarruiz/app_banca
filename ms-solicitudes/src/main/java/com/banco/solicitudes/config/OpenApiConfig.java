package com.banco.solicitudes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI solicitudesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Solicitudes de Apertura")
                        .version("1.0.0")
                        .description("Microservicio que recibe las solicitudes de apertura de "
                                + "productos financieros de los clientes. Valida cada solicitud "
                                + "contra el microservicio de productos (REST) y consume el evento "
                                + "Kafka de producto desactivado para rechazar solicitudes pendientes."));
    }
}
