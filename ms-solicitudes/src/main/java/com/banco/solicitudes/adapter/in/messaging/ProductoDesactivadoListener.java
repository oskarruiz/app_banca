package com.banco.solicitudes.adapter.in.messaging;

import com.banco.solicitudes.domain.port.in.RechazarPorProductoDesactivadoUseCase;
import com.banco.solicitudes.domain.port.out.EventoProcesadoPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor del evento ProductoDesactivado emitido por el
 * microservicio de productos. Es idempotente: si el mismo evento
 * llega dos veces (rebalanceo o reentrega), la segunda vez se
 * detecta por eventId y se ignora sin fallar.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProductoDesactivadoListener {

    private final RechazarPorProductoDesactivadoUseCase rechazarUseCase;
    private final EventoProcesadoPort eventosProcesados;

    @KafkaListener(topics = "${kafka.topic.producto-desactivado}")
    public void onProductoDesactivado(ProductoDesactivadoMessage evento) {

        String eventId = evento != null ? evento.getEventId() : null;
        String codigoProducto = evento != null && evento.getData() != null
                ? evento.getData().getCodigoProducto()
                : null;

        log.info("Evento recibido producto.desactivado - eventId: {}, producto: {}",
                eventId, codigoProducto);

        if (eventId == null || codigoProducto == null) {
            log.warn("Evento sin eventId o codigoProducto; se descarta");
            return;
        }

        // Idempotencia: el mismo evento dos veces no duplica efectos.
        if (eventosProcesados.yaProcesado(eventId)) {
            log.info("Evento {} ya procesado; se ignora", eventId);
            return;
        }

        int rechazadas = rechazarUseCase.rechazarPendientesPorProducto(
                codigoProducto, "producto desactivado");

        eventosProcesados.registrar(eventId, evento.getEventType());

        log.info("Evento {} procesado: {} solicitudes rechazadas para el producto {}",
                eventId, rechazadas, codigoProducto);
    }
}
