package com.banco.solicitudes.application.service;

import com.banco.solicitudes.domain.exception.ProductoNoEncontradoException;
import com.banco.solicitudes.domain.exception.ProductoServiceUnavailableException;
import com.banco.solicitudes.domain.exception.SolicitudDuplicadaException;
import com.banco.solicitudes.domain.exception.SolicitudNotFoundException;
import com.banco.solicitudes.domain.model.EstadoSolicitud;
import com.banco.solicitudes.domain.model.Moneda;
import com.banco.solicitudes.domain.model.ProductoInfo;
import com.banco.solicitudes.domain.model.Solicitud;
import com.banco.solicitudes.domain.port.out.ProductoClientPort;
import com.banco.solicitudes.domain.port.out.SolicitudRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios del servicio de solicitudes.
 * Incluye la prueba obligatoria que SIMULA la respuesta del
 * microservicio de productos (mock del ProductoClientPort).
 */
@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock
    private SolicitudRepositoryPort repositorio;

    @Mock
    private ProductoClientPort productoClient;

    @InjectMocks
    private SolicitudService service;

    private Solicitud solicitud;

    @BeforeEach
    void setUp() {
        solicitud = Solicitud.builder()
                .numeroDocumento("1032456789")
                .codigoProducto("CA-001")
                .montoInicial(new BigDecimal("200000"))
                .moneda(Moneda.COP)
                .build();
    }

    private ProductoInfo.ProductoInfoBuilder productoValido() {
        return ProductoInfo.builder()
                .codigo("CA-001")
                .activo(true)
                .moneda(Moneda.COP)
                .montoMinimo(new BigDecimal("50000"));
    }

    @Nested
    @DisplayName("Crear solicitud simulando el microservicio de productos")
    class Crear {

        @Test
        void deberiaQuedarPendienteCuandoPasaTodasLasValidaciones() {
            // Simula la respuesta del otro microservicio: producto activo,
            // misma moneda y monto mínimo cubierto.
            when(productoClient.consultarProducto("CA-001"))
                    .thenReturn(productoValido().build());
            when(repositorio.existePendientePorClienteYProducto("1032456789", "CA-001"))
                    .thenReturn(false);
            when(repositorio.guardar(any(Solicitud.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Solicitud resultado = service.crear(solicitud);

            assertThat(resultado.getEstado()).isEqualTo(EstadoSolicitud.PENDIENTE);
            assertThat(resultado.getMotivoRechazo()).isNull();
            verify(repositorio).guardar(any(Solicitud.class));
        }

        @Test
        void deberiaRechazarseCuandoElProductoEstaInactivo() {
            when(productoClient.consultarProducto("CA-001"))
                    .thenReturn(productoValido().activo(false).build());
            when(repositorio.guardar(any(Solicitud.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Solicitud resultado = service.crear(solicitud);

            assertThat(resultado.getEstado()).isEqualTo(EstadoSolicitud.RECHAZADA);
            assertThat(resultado.getMotivoRechazo()).contains("inactivo");
        }

        @Test
        void deberiaRechazarseCuandoLaMonedaNoCoincide() {
            when(productoClient.consultarProducto("CA-001"))
                    .thenReturn(productoValido().moneda(Moneda.USD).build());
            when(repositorio.guardar(any(Solicitud.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Solicitud resultado = service.crear(solicitud);

            assertThat(resultado.getEstado()).isEqualTo(EstadoSolicitud.RECHAZADA);
            assertThat(resultado.getMotivoRechazo()).contains("moneda");
        }

        @Test
        void deberiaRechazarseCuandoElMontoNoCubreElMinimo() {
            when(productoClient.consultarProducto("CA-001"))
                    .thenReturn(productoValido().montoMinimo(new BigDecimal("1000000")).build());
            when(repositorio.guardar(any(Solicitud.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Solicitud resultado = service.crear(solicitud);

            assertThat(resultado.getEstado()).isEqualTo(EstadoSolicitud.RECHAZADA);
            assertThat(resultado.getMotivoRechazo()).contains("monto");
        }

        @Test
        void deberiaRechazarDuplicoDeSolicitudPendiente() {
            when(repositorio.existePendientePorClienteYProducto("1032456789", "CA-001"))
                    .thenReturn(true);

            assertThatThrownBy(() -> service.crear(solicitud))
                    .isInstanceOf(SolicitudDuplicadaException.class);

            verify(repositorio, never()).guardar(any(Solicitud.class));
        }

        @Test
        void deberiaFallarCuandoElProductoNoExiste() {
            when(productoClient.consultarProducto("CA-001"))
                    .thenThrow(new ProductoNoEncontradoException("CA-001"));

            assertThatThrownBy(() -> service.crear(solicitud))
                    .isInstanceOf(ProductoNoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("Aprobar solicitudes")
    class Aprobar {

        @Test
        void deberiaAprobarSolicitudPendiente() {
            Solicitud pendiente = solicitud.toBuilder()
                    .id(1L)
                    .estado(EstadoSolicitud.PENDIENTE)
                    .fechaCreacion(LocalDateTime.now())
                    .build();
            when(repositorio.buscarPorId(1L)).thenReturn(Optional.of(pendiente));
            when(repositorio.guardar(any(Solicitud.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Solicitud resultado = service.aprobar(1L);

            assertThat(resultado.getEstado()).isEqualTo(EstadoSolicitud.APROBADA);
            assertThat(resultado.getFechaAprobacion()).isNotNull();
        }

        @Test
        void deberiaFallarSiLaSolicitudYaFueResuelta() {
            Solicitud aprobada = solicitud.toBuilder()
                    .id(2L)
                    .estado(EstadoSolicitud.APROBADA)
                    .build();
            when(repositorio.buscarPorId(2L)).thenReturn(Optional.of(aprobada));

            assertThatThrownBy(() -> service.aprobar(2L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("PENDIENTE");
        }

        @Test
        void deberiaFallarSiLaSolicitudNoExiste() {
            when(repositorio.buscarPorId(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.aprobar(99L))
                    .isInstanceOf(SolicitudNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Consultar solicitudes")
    class Consultar {

        @Test
        void deberiaRetornarSolicitudPorId() {
            Solicitud guardada = solicitud.toBuilder()
                    .id(1L)
                    .estado(EstadoSolicitud.PENDIENTE)
                    .build();
            when(repositorio.buscarPorId(1L)).thenReturn(Optional.of(guardada));

            assertThat(service.consultarPorId(1L).getId()).isEqualTo(1L);
        }

        @Test
        void deberiaListarSolicitudesDeUnCliente() {
            Solicitud guardada = solicitud.toBuilder()
                    .id(1L)
                    .estado(EstadoSolicitud.PENDIENTE)
                    .build();
            when(repositorio.buscarPorCliente("1032456789"))
                    .thenReturn(List.of(guardada));

            assertThat(service.listarPorCliente("1032456789")).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Evento de producto desactivado")
    class RechazarPorProducto {

        @Test
        void deberiaRechazarPendientesDelProducto() {
            when(repositorio.rechazarPendientesPorProducto(eq("CA-001"), anyString()))
                    .thenReturn(3);

            int rechazadas = service.rechazarPendientesPorProducto("CA-001", "producto desactivado");

            assertThat(rechazadas).isEqualTo(3);
        }
    }
}
