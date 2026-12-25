package com.banco.productos.domain.port.out;

import com.banco.productos.domain.model.Producto;

/**
 * Puerto de salida: Publicador de eventos
 */
public interface EventPublisherPort {
    
    void publicarProductoDesactivado(Producto producto);
}
