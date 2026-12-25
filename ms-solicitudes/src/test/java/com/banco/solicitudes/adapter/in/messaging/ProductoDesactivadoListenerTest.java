package com.banco.solicitudes.adapter.in.messaging;

import com.banco.solicitudes.domain.port.in.RechazarPorProductoDesactivadoUseCase;
import com.banco.solicitudes.domain.port.out.EventoProcesadoPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests del consumidor Kafka: verifica la idempotencia
 * (el mismo evento dos veces no produce efectos duplicados).
 */
@ExtendWith(MockitoExtension.class)
class ProductoDesactivadoListenerTest {

    @Mock
    private RechazarPorProductoDesactivadoUseCase rechazarUseCase;

    @Mock
    private EventoProcesadoPort eventosProcesados;

    @InjectMocks
    private ProductoDesactivadoListener listener;

    private ProductoDesactivadoMessage evento;

    @BeforeEach
    void setUp() {
        evento = ProductoDesactivadoMessage.builder()
                .eventId("evento-123")
                .eventType("ProductoDesactivado")
                .data(ProductoDesactivadoMessage.ProductoDesactivadoData.builder()
                        .codigoProducto("CA-001")
                        .nombreProducto("Cuenta de Ahorros Básica")
                        .motivo("Producto desactivado por administrador")
                        .build())
                .build();
    }

    @Test
    @DisplayName("Debe rechazar las solicitudes pendientes del producto desactivado")
    void procesaEventoYRechazaSolicitudes() {
        when(eventosProcesados.yaProcesado("evento-123")).thenReturn(false);
        when(rechazarUseCase.rechazarPendientesPorProducto("CA-001", "producto desactivado"))
                .thenReturn(4);

        listener.onProductoDesactivado(evento);

        verify(rechazarUseCase).rechazarPendientesPorProducto("CA-001", "producto desactivado");
        verify(eventosProcesados).registrar("evento-123", "ProductoDesactivado");
    }

    @Test
    @DisplayName("Debe ignorar el mismo evento cuando llega dos veces (idempotencia)")
    void ignoraEventoDuplicado() {
        when(eventosProcesados.yaProcesado("evento-123")).thenReturn(true);

        listener.onProductoDesactivado(evento);

        verify(rechazarUseCase, never()).rechazarPendientesPorProducto(anyString(), anyString());
        verify(eventosProcesados, never()).registrar(anyString(), anyString());
    }

    @Test
    @DisplayName("Debe descartar eventos mal formados sin fallar")
    void descartaEventoInvalido() {
        listener.onProductoDesactivado(null);

        verify(rechazarUseCase, never()).rechazarPendientesPorProducto(anyString(), anyString());
        verify(eventosProcesados, never()).registrar(anyString(), anyString());
    }
}
