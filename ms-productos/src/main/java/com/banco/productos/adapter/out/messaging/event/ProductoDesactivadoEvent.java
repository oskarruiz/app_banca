package com.banco.productos.adapter.out.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evento que se publica cuando un producto es desactivado
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDesactivadoEvent {

    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private String version;
    private ProductoDesactivadoData data;
    private EventMetadata metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductoDesactivadoData {
        private String codigoProducto;
        private String nombreProducto;
        private String tipoProducto;
        private LocalDateTime fechaDesactivacion;
        private String motivo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventMetadata {
        private String correlationId;
        private String usuarioResponsable;
        private String origen;
    }

    public static ProductoDesactivadoEvent crear(String codigoProducto, 
                                                  String nombreProducto, 
                                                  String tipoProducto,
                                                  String correlationId) {
        return ProductoDesactivadoEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("ProductoDesactivado")
                .timestamp(LocalDateTime.now())
                .version("1.0")
                .data(ProductoDesactivadoData.builder()
                        .codigoProducto(codigoProducto)
                        .nombreProducto(nombreProducto)
                        .tipoProducto(tipoProducto)
                        .fechaDesactivacion(LocalDateTime.now())
                        .motivo("Producto desactivado por administrador")
                        .build())
                .metadata(EventMetadata.builder()
                        .correlationId(correlationId)
                        .usuarioResponsable("SYSTEM")
                        .origen("ms-productos")
                        .build())
                .build();
    }
}
