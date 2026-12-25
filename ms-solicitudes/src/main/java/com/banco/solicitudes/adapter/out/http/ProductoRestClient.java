package com.banco.solicitudes.adapter.out.http;

import com.banco.solicitudes.domain.exception.ProductoNoEncontradoException;
import com.banco.solicitudes.domain.model.Moneda;
import com.banco.solicitudes.domain.model.ProductoInfo;
import com.banco.solicitudes.domain.port.out.ProductoClientPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

/**
 * Adaptador REST (RestClient de Spring 6) hacia el microservicio de
 * productos. Propaga el correlationId para trazabilidad entre ambos
 * microservicios. El timeout se configura en RestClientConfig.
 */
@Component
@Slf4j
public class ProductoRestClient implements ProductoClientPort {

    private final RestClient restClient;

    public ProductoRestClient(RestClient productoRestClient) {
        this.restClient = productoRestClient;
    }

    @Override
    public ProductoInfo consultarProducto(String codigo) {
        try {
            ProductoDTO respuesta = restClient.get()
                    .uri("/api/v1/productos/{codigo}", codigo)
                    .retrieve()
                    .body(ProductoDTO.class);

            if (respuesta == null) {
                throw new ProductoNoEncontradoException(codigo);
            }

            return ProductoInfo.builder()
                    .codigo(respuesta.codigo())
                    .activo("ACTIVO".equalsIgnoreCase(respuesta.estado()))
                    .moneda(Moneda.valueOf(respuesta.moneda()))
                    .montoMinimo(respuesta.montoMinimo())
                    .build();

        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Producto {} no encontrado en el microservicio de productos", codigo);
            throw new ProductoNoEncontradoException(codigo);
        }
    }

    /**
     * DTO de transporte del contrato REST del microservicio de productos.
     */
    record ProductoDTO(String codigo,
                       String nombre,
                       String tipo,
                       String estado,
                       String moneda,
                       BigDecimal montoMinimo) {
    }
}
