package com.banco.solicitudes.adapter.in.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mensaje consumido del tópico producto.desactivado (contrato JSON
 * del evento publicado por el microservicio de productos).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDesactivadoMessage {

    private String eventId;
    private String eventType;
    private DataPayload data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataPayload {
        private String codigoProducto;
        private String nombreProducto;
        private String motivo;
    }
}
