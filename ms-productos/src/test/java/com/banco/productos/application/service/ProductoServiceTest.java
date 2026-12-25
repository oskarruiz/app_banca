package com.banco.productos.application.service;

import com.banco.productos.domain.exception.DuplicateProductoException;
import com.banco.productos.domain.exception.ProductoNotFoundException;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Moneda;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import com.banco.productos.domain.port.out.EventPublisherPort;
import com.banco.productos.domain.port.out.ProductoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios del servicio de aplicación con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepositoryPort repositorio;

    @Mock
    private EventPublisherPort eventPublisher;

    @InjectMocks
    private ProductoService service;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = Producto.builder()
                .id(1L)
                .codigo("CA-001")
                .nombre("Cuenta de Ahorros Básica")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Cuenta tradicional")
                .tasaInteresAnual(new BigDecimal("1.50"))
                .montoMinimo(new BigDecimal("50000"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.ACTIVO)
                .fechaCreacion(LocalDateTime.now())
                .fechaActualizacion(LocalDateTime.now())
                .version(0L)
                .build();
    }

    @Nested
    @DisplayName("Crear producto")
    class Crear {

        @Test
        void deberiaCrearProductoConEstadoActivo() {
            Producto nuevo = producto.toBuilder().id(null).estado(null).build();
            when(repositorio.existePorCodigo("CA-001")).thenReturn(false);
            when(repositorio.guardar(any(Producto.class))).thenReturn(producto);

            Producto resultado = service.crear(nuevo);

            assertThat(resultado.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
            assertThat(resultado.getCodigo()).isEqualTo("CA-001");
            verify(repositorio).guardar(any(Producto.class));
        }

        @Test
        void deberiaRechazarCodigoDuplicado() {
            when(repositorio.existePorCodigo("CA-001")).thenReturn(true);

            assertThatThrownBy(() -> service.crear(producto))
                    .isInstanceOf(DuplicateProductoException.class);

            verify(repositorio, never()).guardar(any(Producto.class));
        }
    }

    @Nested
    @DisplayName("Consultar producto")
    class Consultar {

        @Test
        void deberiaRetornarProductoPorCodigo() {
            when(repositorio.buscarPorCodigo("CA-001")).thenReturn(Optional.of(producto));

            Producto resultado = service.consultarPorCodigo("CA-001");

            assertThat(resultado.getCodigo()).isEqualTo("CA-001");
        }

        @Test
        void deberiaFallarSiNoExiste() {
            when(repositorio.buscarPorCodigo("XX-999")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.consultarPorCodigo("XX-999"))
                    .isInstanceOf(ProductoNotFoundException.class);
        }

        @Test
        void deberiaListarConFiltrosYPaginacion() {
            Pageable pageable = PageRequest.of(0, 10);
            when(repositorio.buscarConFiltros(eq(TipoProducto.CUENTA_AHORROS),
                    eq(EstadoProducto.ACTIVO), any(), any(), eq(pageable)))
                    .thenReturn(new PageImpl<>(List.of(producto), pageable, 1));

            var pagina = service.listar(TipoProducto.CUENTA_AHORROS,
                    EstadoProducto.ACTIVO, new BigDecimal("0"), new BigDecimal("50"), pageable);

            assertThat(pagina.getTotalElements()).isEqualTo(1);
            assertThat(pagina.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Actualizar producto")
    class Actualizar {

        @Test
        void deberiaActualizarCamposSinModificarCodigo() {
            Producto cambios = producto.toBuilder()
                    .nombre("Cuenta de Ahorros Renovada")
                    .tasaInteresAnual(new BigDecimal("3.00"))
                    .build();
            when(repositorio.buscarPorCodigo("CA-001")).thenReturn(Optional.of(producto));
            when(repositorio.guardar(any(Producto.class))).thenReturn(producto);

            Producto resultado = service.actualizar("CA-001", cambios);

            assertThat(resultado.getNombre()).isEqualTo("Cuenta de Ahorros Renovada");
            ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
            verify(repositorio).guardar(captor.capture());
            assertThat(captor.getValue().getCodigo()).isEqualTo("CA-001");
        }

        @Test
        void deberiaRechazarActualizacionDeProductoInactivo() {
            producto.setEstado(EstadoProducto.INACTIVO);
            when(repositorio.buscarPorCodigo("CA-001")).thenReturn(Optional.of(producto));

            assertThatThrownBy(() -> service.actualizar("CA-001", producto))
                    .hasMessageContaining("inactivo");

            verify(repositorio, never()).guardar(any(Producto.class));
        }
    }

    @Nested
    @DisplayName("Desactivar producto y publicar evento")
    class Desactivar {

        @Test
        void deberiaDesactivarYPublicarEventoKafka() {
            when(repositorio.buscarPorCodigo("CA-001")).thenReturn(Optional.of(producto));
            when(repositorio.guardar(any(Producto.class))).thenReturn(producto);

            Producto resultado = service.desactivar("CA-001");

            assertThat(resultado.getEstado()).isEqualTo(EstadoProducto.INACTIVO);
            verify(eventPublisher).publicarProductoDesactivado(any(Producto.class));
        }

        @Test
        void noDeberiaPublicarEventoSiYaEstabaInactivo() {
            producto.setEstado(EstadoProducto.INACTIVO);
            when(repositorio.buscarPorCodigo("CA-001")).thenReturn(Optional.of(producto));

            service.desactivar("CA-001");

            verify(eventPublisher, never()).publicarProductoDesactivado(any());
        }

        @Test
        void deberiaActivarProductoInactivo() {
            producto.setEstado(EstadoProducto.INACTIVO);
            when(repositorio.buscarPorCodigo("CA-001")).thenReturn(Optional.of(producto));
            when(repositorio.guardar(any(Producto.class))).thenReturn(producto);

            Producto resultado = service.activar("CA-001");

            assertThat(resultado.getEstado()).isEqualTo(EstadoProducto.ACTIVO);
            verify(eventPublisher, never()).publicarProductoDesactivado(any());
        }
    }
}
