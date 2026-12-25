package com.banco.productos.integration;

import com.banco.productos.adapter.in.rest.dto.ProductoRequestDTO;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Moneda;
import com.banco.productos.domain.model.TipoProducto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.OracleContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración usando Testcontainers con Oracle real.
 * Valida el flujo completo desde el controlador hasta la base de datos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductoIntegrationTest {

    @Container
    static OracleContainer oracle = new OracleContainer("gvenzl/oracle-xe:21-slim")
            .withUsername("test_user")
            .withPassword("test_pass")
            .withReuse(true);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", oracle::getJdbcUrl);
        registry.add("spring.datasource.username", oracle::getUsername);
        registry.add("spring.datasource.password", oracle::getPassword);
        registry.add("spring.flyway.url", oracle::getJdbcUrl);
        registry.add("spring.flyway.user", oracle::getUsername);
        registry.add("spring.flyway.password", oracle::getPassword);
        // Deshabilitar Kafka para tests de integración Oracle
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:29092");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeCrearProductoEnOracleReal() throws Exception {
        // Given
        ProductoRequestDTO request = ProductoRequestDTO.builder()
                .codigo("PROD-INT-001")
                .nombre("Producto Test Integración")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Producto de prueba con Oracle real")
                .tasaInteresAnual(new BigDecimal("3.5"))
                .montoMinimo(new BigDecimal("100000"))
                .moneda(Moneda.COP)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("PROD-INT-001"))
                .andExpect(jsonPath("$.nombre").value("Producto Test Integración"))
                .andExpect(jsonPath("$.tipo").value("CUENTA_AHORROS"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void debeConsultarProductoPorCodigoDesdeOracle() throws Exception {
        // Given - Crear producto primero
        ProductoRequestDTO request = ProductoRequestDTO.builder()
                .codigo("PROD-INT-002")
                .nombre("Producto Consulta")
                .tipo(TipoProducto.CUENTA_CORRIENTE)
                .descripcion("Test de consulta")
                .tasaInteresAnual(BigDecimal.ZERO)
                .montoMinimo(new BigDecimal("50000"))
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // When & Then
        mockMvc.perform(get("/api/v1/productos/PROD-INT-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("PROD-INT-002"))
                .andExpect(jsonPath("$.nombre").value("Producto Consulta"))
                .andExpect(jsonPath("$.tipo").value("CUENTA_CORRIENTE"));
    }

    @Test
    void debeActualizarProductoEnOracle() throws Exception {
        // Given - Crear producto
        ProductoRequestDTO createRequest = ProductoRequestDTO.builder()
                .codigo("PROD-INT-003")
                .nombre("Producto Original")
                .tipo(TipoProducto.CDT)
                .descripcion("Descripción original")
                .tasaInteresAnual(new BigDecimal("4.0"))
                .montoMinimo(new BigDecimal("1000000"))
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)));

        // When - Actualizar
        ProductoRequestDTO updateRequest = ProductoRequestDTO.builder()
                .codigo("PROD-INT-003")
                .nombre("Producto Actualizado")
                .tipo(TipoProducto.CDT)
                .descripcion("Descripción actualizada")
                .tasaInteresAnual(new BigDecimal("5.0"))
                .montoMinimo(new BigDecimal("1500000"))
                .moneda(Moneda.COP)
                .build();

        // Then
        mockMvc.perform(put("/api/v1/productos/PROD-INT-003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Producto Actualizado"))
                .andExpect(jsonPath("$.descripcion").value("Descripción actualizada"))
                .andExpect(jsonPath("$.tasaInteresAnual").value(5.0))
                .andExpect(jsonPath("$.montoMinimo").value(1500000));
    }

    @Test
    void debeDesactivarProductoEnOracle() throws Exception {
        // Given
        ProductoRequestDTO request = ProductoRequestDTO.builder()
                .codigo("PROD-INT-004")
                .nombre("Producto Para Desactivar")
                .tipo(TipoProducto.TARJETA_CREDITO)
                .descripcion("Test desactivación")
                .tasaInteresAnual(new BigDecimal("18.0"))
                .montoMinimo(BigDecimal.ZERO)
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // When & Then
        mockMvc.perform(patch("/api/v1/productos/PROD-INT-004/desactivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("INACTIVO"));

        // Verificar que se desactivó
        mockMvc.perform(get("/api/v1/productos/PROD-INT-004"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("INACTIVO"));
    }

    @Test
    void debeActivarProductoDesactivadoEnOracle() throws Exception {
        // Given - Crear y desactivar
        ProductoRequestDTO request = ProductoRequestDTO.builder()
                .codigo("PROD-INT-005")
                .nombre("Producto Para Reactivar")
                .tipo(TipoProducto.CREDITO_CONSUMO)
                .descripcion("Test reactivación")
                .tasaInteresAnual(new BigDecimal("12.5"))
                .montoMinimo(new BigDecimal("500000"))
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(patch("/api/v1/productos/PROD-INT-005/desactivar"));

        // When & Then
        mockMvc.perform(patch("/api/v1/productos/PROD-INT-005/activar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void debeListarProductosDesdeOracle() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void debeRechazarProductoConCodigoDuplicado() throws Exception {
        // Given
        ProductoRequestDTO request = ProductoRequestDTO.builder()
                .codigo("PROD-DUP-001")
                .nombre("Producto Original")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Test duplicado")
                .tasaInteresAnual(new BigDecimal("3.0"))
                .montoMinimo(new BigDecimal("100000"))
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // When & Then - Intentar crear con mismo código
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void debeValidarMonedaUSDSoloEnAhorrosYCDT() throws Exception {
        // Given - USD en Cuenta Corriente (no permitido)
        ProductoRequestDTO requestInvalido = ProductoRequestDTO.builder()
                .codigo("PROD-USD-001")
                .nombre("Cuenta Corriente USD")
                .tipo(TipoProducto.CUENTA_CORRIENTE)
                .descripcion("Test validación USD")
                .tasaInteresAnual(BigDecimal.ZERO)
                .montoMinimo(new BigDecimal("100"))
                .moneda(Moneda.USD)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());
    }
}
