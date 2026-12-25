package com.banco.solicitudes.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Mensaje consumido del tópico producto.desactivado (contrato JSON
 * del evento publicado por el microservicio de productos).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductoDesactivadoMessage {

    private String eventId;
    private String eventType;
    private ProductoDesactivadoData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProductoDesactivadoData {
        private String codigoProducto;
        private String nombreProducto;
        private String tipoProducto;
        private LocalDateTime fechaDesactivacion; // Cambiado de String a LocalDateTime
        private String motivo;
    }
    
    public String getCodigoProducto() {
        return data != null ? data.getCodigoProducto() : null;
    }
}
