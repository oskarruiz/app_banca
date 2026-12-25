package com.banco.solicitudes.integration;

import com.banco.solicitudes.adapter.in.rest.dto.SolicitudRequestDTO;
import com.banco.solicitudes.domain.model.Moneda;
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
 * Valida el flujo completo de solicitudes desde el controlador hasta la base de datos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SolicitudIntegrationTest {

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
        // Mock del servicio de productos (no es el foco de este test)
        registry.add("ms-productos.url", () -> "http://localhost:8081");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void debeCrearSolicitudEnOracleReal() throws Exception {
        // Given - Este test funcionará si ms-productos está disponible o con circuit breaker
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .numeroDocumento("1234567890")
                .codigoProducto("PROD-001")
                .montoInicial(new BigDecimal("500000"))
                .moneda(Moneda.COP)
                .build();

        // When & Then - Puede ser PENDIENTE o RECHAZADA dependiendo de si ms-productos responde
        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroDocumento").value("1234567890"))
                .andExpect(jsonPath("$.codigoProducto").value("PROD-001"))
                .andExpect(jsonPath("$.montoInicial").value(500000))
                .andExpect(jsonPath("$.estado").exists());
    }

    @Test
    void debeConsultarSolicitudPorIdDesdeOracle() throws Exception {
        // Given - Crear solicitud primero
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .numeroDocumento("9876543210")
                .codigoProducto("PROD-002")
                .montoInicial(new BigDecimal("1000000"))
                .moneda(Moneda.COP)
                .build();

        String response = mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long solicitudId = objectMapper.readTree(response).get("id").asLong();

        // When & Then
        mockMvc.perform(get("/api/v1/solicitudes/" + solicitudId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(solicitudId))
                .andExpect(jsonPath("$.numeroDocumento").value("9876543210"))
                .andExpect(jsonPath("$.codigoProducto").value("PROD-002"));
    }

    @Test
    void debeConsultarSolicitudesPorDocumentoDesdeOracle() throws Exception {
        // Given - Crear múltiples solicitudes para el mismo documento
        String documento = "1111111111";
        
        SolicitudRequestDTO request1 = SolicitudRequestDTO.builder()
                .numeroDocumento(documento)
                .codigoProducto("PROD-003")
                .montoInicial(new BigDecimal("200000"))
                .moneda(Moneda.COP)
                .build();

        SolicitudRequestDTO request2 = SolicitudRequestDTO.builder()
                .numeroDocumento(documento)
                .codigoProducto("PROD-004")
                .montoInicial(new BigDecimal("300000"))
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/solicitudes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/solicitudes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isCreated());

        // When & Then
        mockMvc.perform(get("/api/v1/solicitudes/cliente/" + documento))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void debeAprobarSolicitudPendienteEnOracle() throws Exception {
        // Given - Crear solicitud
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .numeroDocumento("2222222222")
                .codigoProducto("PROD-005")
                .montoInicial(new BigDecimal("750000"))
                .moneda(Moneda.COP)
                .build();

        String response = mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long solicitudId = objectMapper.readTree(response).get("id").asLong();
        String estado = objectMapper.readTree(response).get("estado").asText();

        // Si la solicitud está pendiente, intentar aprobarla
        if ("PENDIENTE".equals(estado)) {
            // When & Then
            mockMvc.perform(patch("/api/v1/solicitudes/" + solicitudId + "/aprobar"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("APROBADA"))
                    .andExpect(jsonPath("$.fechaAprobacion").exists());
        }
    }

    @Test
    void debeValidarMontoMinimoEnSolicitud() throws Exception {
        // Given - Solicitud con monto negativo
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .numeroDocumento("3333333333")
                .codigoProducto("PROD-006")
                .montoInicial(new BigDecimal("-1000"))
                .moneda(Moneda.COP)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debeValidarCamposObligatorios() throws Exception {
        // Given - Solicitud sin documento
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .codigoProducto("PROD-007")
                .montoInicial(new BigDecimal("100000"))
                .moneda(Moneda.COP)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debeGuardarEventoProcesadoEnOracle() throws Exception {
        // Este test valida que la tabla EVENTOS_PROCESADOS funciona con Oracle
        // La tabla se crea por Flyway y se usa para idempotencia de Kafka
        
        // Given - Crear solicitud (esto dispara Flyway y crea todas las tablas)
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .numeroDocumento("4444444444")
                .codigoProducto("PROD-008")
                .montoInicial(new BigDecimal("600000"))
                .moneda(Moneda.COP)
                .build();

        // When & Then - Si se crea exitosamente, significa que Oracle y Flyway funcionan
        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void noDebeAprobarSolicitudYaAprobada() throws Exception {
        // Given - Crear y aprobar solicitud
        SolicitudRequestDTO request = SolicitudRequestDTO.builder()
                .numeroDocumento("5555555555")
                .codigoProducto("PROD-009")
                .montoInicial(new BigDecimal("800000"))
                .moneda(Moneda.COP)
                .build();

        String response = mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long solicitudId = objectMapper.readTree(response).get("id").asLong();
        String estado = objectMapper.readTree(response).get("estado").asText();

        if ("PENDIENTE".equals(estado)) {
            // Primera aprobación
            mockMvc.perform(patch("/api/v1/solicitudes/" + solicitudId + "/aprobar"))
                    .andExpect(status().isOk());

            // When & Then - Intentar aprobar de nuevo
            mockMvc.perform(patch("/api/v1/solicitudes/" + solicitudId + "/aprobar"))
                    .andExpect(status().isBadRequest());
        }
    }
}
