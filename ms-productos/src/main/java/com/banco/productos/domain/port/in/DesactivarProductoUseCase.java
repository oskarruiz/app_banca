package com.banco.productos.domain.port.in;

import com.banco.productos.domain.model.Producto;

/**
 * Puerto de entrada: Desactivar/Activar producto
 */
public interface DesactivarProductoUseCase {
    
    Producto desactivar(String codigo);
    
    Producto activar(String codigo);
}
