package com.banco.productos.domain.port.in;

import com.banco.productos.domain.model.Producto;

/**
 * Puerto de entrada: Crear producto
 */
public interface CrearProductoUseCase {
    Producto crear(Producto producto);
}
