package com.banco.solicitudes.domain.port.in;

/**
 * Puerto de entrada disparado por el evento Kafka de producto
 * desactivado: rechaza las solicitudes pendientes de ese producto.
 */
public interface RechazarPorProductoDesactivadoUseCase {

    int rechazarPendientesPorProducto(String codigoProducto, String motivo);
}
