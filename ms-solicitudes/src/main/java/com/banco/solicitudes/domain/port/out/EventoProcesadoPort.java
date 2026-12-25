package com.banco.solicitudes.domain.port.out;

/**
 * Puerto de salida: registro de eventos Kafka ya procesados
 * (idempotencia del consumidor).
 */
public interface EventoProcesadoPort {

    boolean yaProcesado(String eventId);

    void registrar(String eventId, String tipoEvento);
}
