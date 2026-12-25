package com.banco.productos.domain.model;

import com.banco.productos.domain.exception.BusinessValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitarios de la entidad de dominio Producto
 * (reglas de negocio puras, sin Spring ni BD).
 */
class ProductoTest {

    private Producto.ProductoBuilder productoValido() {
        return Producto.builder()
                .codigo("CA-001")
                .nombre("Cuenta de Ahorros Básica")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Cuenta tradicional")
                .tasaInteresAnual(new BigDecimal("1.50"))
                .montoMinimo(new BigDecimal("50000"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.ACTIVO);
    }

    @Nested
    @DisplayName("Regla: código único y obligatorio")
    class Codigo {

        @Test
        void deberiaFallarSiCodigoEsNulo() {
            Producto producto = productoValido().codigo(null).build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("código");
        }

        @Test
        void deberiaFallarSiCodigoEsVacio() {
            Producto producto = productoValido().codigo("   ").build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class);
        }
    }

    @Nested
    @DisplayName("Regla: nombre obligatorio")
    class Nombre {

        @Test
        void deberiaFallarSiNombreEsNulo() {
            Producto producto = productoValido().nombre(null).build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("nombre");
        }
    }

    @Nested
    @DisplayName("Regla: tasa entre 0% y 100%")
    class TasaInteres {

        @ParameterizedTest
        @CsvSource({"-1.00", "-0.01", "100.01", "150"})
        void deberiaFallarSiTasaEstaFueraDeRango(String tasa) {
            Producto producto = productoValido()
                    .tasaInteresAnual(new BigDecimal(tasa))
                    .build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("tasa");
        }

        @ParameterizedTest
        @CsvSource({"0.00", "1.50", "100.00"})
        void deberiaPasarSiTasaEstaEnRango(String tasa) {
            Producto producto = productoValido()
                    .tasaInteresAnual(new BigDecimal(tasa))
                    .build();
            assertThatCode(producto::validar).doesNotThrowAnyException();
        }

        @Test
        void deberiaFallarSiTasaEsNula() {
            Producto producto = productoValido().tasaInteresAnual(null).build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class);
        }
    }

    @Nested
    @DisplayName("Regla: monto mínimo no negativo")
    class MontoMinimo {

        @ParameterizedTest
        @CsvSource({"-1.00", "-0.01"})
        void deberiaFallarSiMontoMinimoEsNegativo(String monto) {
            Producto producto = productoValido()
                    .montoMinimo(new BigDecimal(monto))
                    .build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("monto");
        }

        @Test
        void deberiaPasarSiMontoMinimoEsCero() {
            Producto producto = productoValido()
                    .montoMinimo(BigDecimal.ZERO)
                    .build();
            assertThatCode(producto::validar).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Regla: USD solo en Cuenta de Ahorros o CDT")
    class MonedaPorTipo {

        @ParameterizedTest
        @CsvSource({"CUENTA_AHORROS", "CDT"})
        void deberiaPermitirUSDEnAhorrosYCdt(String tipo) {
            Producto producto = productoValido()
                    .moneda(Moneda.USD)
                    .tipo(TipoProducto.valueOf(tipo))
                    .build();
            assertThatCode(producto::validar).doesNotThrowAnyException();
        }

        @ParameterizedTest
        @CsvSource({"CUENTA_CORRIENTE", "TARJETA_CREDITO", "CREDITO_CONSUMO"})
        void deberiaRechazarUSDEnOtrosTipos(String tipo) {
            Producto producto = productoValido()
                    .moneda(Moneda.USD)
                    .tipo(TipoProducto.valueOf(tipo))
                    .build();
            assertThatThrownBy(producto::validar)
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("USD");
        }

        @Test
        void deberiaPermitirCOPEnCualquierTipo() {
            Producto producto = productoValido()
                    .moneda(Moneda.COP)
                    .tipo(TipoProducto.CREDITO_CONSUMO)
                    .build();
            assertThatCode(producto::validar).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Regla: producto inactivo no se puede actualizar")
    class ActualizacionInactivo {

        @Test
        void deberiaFallarAlActualizarProductoInactivo() {
            Producto producto = productoValido()
                    .estado(EstadoProducto.INACTIVO)
                    .build();
            assertThatThrownBy(producto::validarActualizacion)
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("inactivo");
        }

        @Test
        void deberiaPermitirActualizarProductoActivo() {
            Producto producto = productoValido().build();
            assertThatCode(producto::validarActualizacion)
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Transiciones de estado")
    class Estado {

        @Test
        void deberiaDesactivarYActivarProducto() {
            Producto producto = productoValido().build();

            producto.desactivar();
            assertThat(producto.isInactivo()).isTrue();
            assertThat(producto.isActivo()).isFalse();

            producto.activar();
            assertThat(producto.isActivo()).isTrue();
        }
    }
}
