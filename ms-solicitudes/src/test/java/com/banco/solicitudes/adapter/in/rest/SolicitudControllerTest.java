package com.banco.solicitudes.adapter.in.rest;

import com.banco.solicitudes.adapter.in.rest.dto.SolicitudRequestDTO;
import com.banco.solicitudes.adapter.in.rest.exception.GlobalExceptionHandler;
import com.banco.solicitudes.adapter.in.rest.mapper.SolicitudMapper;
import com.banco.solicitudes.domain.exception.ProductoServiceUnavailableException;
import com.banco.solicitudes.domain.exception.SolicitudDuplicadaException;
import com.banco.solicitudes.domain.exception.SolicitudNotFoundException;
import com.banco.solicitudes.domain.model.EstadoSolicitud;
import com.banco.solicitudes.domain.model.Moneda;
import com.banco.solicitudes.domain.model.Solicitud;
import com.banco.solicitudes.domain.port.in.AprobarSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.ConsultarSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.CrearSolicitudUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests del controlador REST: códigos HTTP correctos, incluido 503
 * cuando el microservicio de productos no responde (la solicitud ni
 * se aprueba por error ni se pierde en silencio).
 */
@WebMvcTest(controllers = SolicitudController.class)
@Import({SolicitudMapper.class, GlobalExceptionHandler.class})
class SolicitudControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrearSolicitudUseCase crearSolicitudUseCase;

    @MockBean
    private AprobarSolicitudUseCase aprobarSolicitudUseCase;

    @MockBean
    private ConsultarSolicitudUseCase consultarSolicitudUseCase;

    private Solicitud solicitudPendiente() {
        return Solicitud.builder()
                .id(1L)
                .numeroDocumento("1032456789")
                .codigoProducto("CA-001")
                .montoInicial(new BigDecimal("200000"))
                .moneda(Moneda.COP)
                .estado(EstadoSolicitud.PENDIENTE)
                .fechaCreacion(LocalDateTime.now())
                .build();
    }

    private SolicitudRequestDTO requestValido() {
        return SolicitudRequestDTO.builder()
                .numeroDocumento("1032456789")
                .codigoProducto("CA-001")
                .montoInicial(new BigDecimal("200000"))
                .moneda(Moneda.COP)
                .build();
    }

    @Test
    @DisplayName("POST /solicitudes debe retornar 201 con estado PENDIENTE")
    void crearSolicitudPendiente() throws Exception {
        when(crearSolicitudUseCase.crear(any(Solicitud.class))).thenReturn(solicitudPendiente());

        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    @DisplayName("POST /solicitudes debe retornar 201 con estado RECHAZADA y su motivo")
    void crearSolicitudRechazada() throws Exception {
        Solicitud rechazada = solicitudPendiente().toBuilder()
                .estado(EstadoSolicitud.RECHAZADA)
                .motivoRechazo("El monto inicial no cubre el monto mínimo de apertura")
                .build();
        when(crearSolicitudUseCase.crear(any(Solicitud.class))).thenReturn(rechazada);

        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("RECHAZADA"))
                .andExpect(jsonPath("$.motivoRechazo").value(
                        "El monto inicial no cubre el monto mínimo de apertura"));
    }

    @Test
    @DisplayName("POST /solicitudes debe retornar 503 con mensaje claro si productos no responde")
    void crearSolicitudCuandoProductosNoResponde() throws Exception {
        when(crearSolicitudUseCase.crear(any(Solicitud.class)))
                .thenThrow(new ProductoServiceUnavailableException(new RuntimeException("timeout")));

        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "El servicio de productos no está disponible en este momento. "
                                + "Por favor, intente nuevamente en unos minutos."));
    }

    @Test
    @DisplayName("POST /solicitudes debe retornar 409 ante solicitud pendiente duplicada")
    void crearSolicitudDuplicada() throws Exception {
        when(crearSolicitudUseCase.crear(any(Solicitud.class)))
                .thenThrow(new SolicitudDuplicadaException("1032456789", "CA-001"));

        mockMvc.perform(post("/api/v1/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "El cliente con documento '1032456789' ya tiene una solicitud "
                                + "pendiente del producto 'CA-001'"));
    }

    @Test
    @DisplayName("PATCH /solicitudes/{id}/aprobar debe retornar 200 con estado APROBADA")
    void aprobarSolicitud() throws Exception {
        Solicitud aprobada = solicitudPendiente().toBuilder()
                .estado(EstadoSolicitud.APROBADA)
                .fechaAprobacion(LocalDateTime.now())
                .build();
        when(aprobarSolicitudUseCase.aprobar(1L)).thenReturn(aprobada);

        mockMvc.perform(patch("/api/v1/solicitudes/1/aprobar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));
    }

    @Test
    @DisplayName("PATCH /solicitudes/{id}/aprobar debe retornar 404 si no existe")
    void aprobarSolicitudInexistente() throws Exception {
        when(aprobarSolicitudUseCase.aprobar(99L))
                .thenThrow(new SolicitudNotFoundException(99L));

        mockMvc.perform(patch("/api/v1/solicitudes/99/aprobar"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /solicitudes/{id} debe retornar 200 con la solicitud")
    void consultarSolicitudPorId() throws Exception {
        when(consultarSolicitudUseCase.consultarPorId(1L)).thenReturn(solicitudPendiente());

        mockMvc.perform(get("/api/v1/solicitudes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoProducto").value("CA-001"));
    }

    @Test
    @DisplayName("GET /solicitudes/cliente/{documento} debe retornar la lista")
    void listarSolicitudesDeCliente() throws Exception {
        when(consultarSolicitudUseCase.listarPorCliente("1032456789"))
                .thenReturn(List.of(solicitudPendiente()));

        mockMvc.perform(get("/api/v1/solicitudes/cliente/1032456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
