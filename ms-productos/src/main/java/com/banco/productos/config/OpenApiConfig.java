package com.banco.productos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Productos Financieros")
                        .version("1.0.0")
                        .description("Microservicio dueño del catálogo de productos financieros del banco: "
                                + "cuentas de ahorros, cuentas corrientes, CDT, tarjetas de crédito y "
                                + "créditos de consumo. Publica eventos Kafka cuando un producto se desactiva.")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("dev@banco.com")));
    }
}
