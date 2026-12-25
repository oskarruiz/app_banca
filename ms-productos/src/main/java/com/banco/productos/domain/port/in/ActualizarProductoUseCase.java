package com.banco.productos.domain.port.in;

import com.banco.productos.domain.model.Producto;

/**
 * Puerto de entrada: Actualizar producto
 */
public interface ActualizarProductoUseCase {
    Producto actualizar(String codigo, Producto producto);
}
