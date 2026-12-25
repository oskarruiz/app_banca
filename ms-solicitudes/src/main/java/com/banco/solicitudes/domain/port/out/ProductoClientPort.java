package com.banco.solicitudes.domain.port.out;

import com.banco.solicitudes.domain.model.ProductoInfo;

/**
 * Puerto de salida: cliente REST hacia el microservicio de productos
 * (comunicación directa obligatoria entre microservicios).
 */
public interface ProductoClientPort {

    /**
     * Consulta el producto por código. Lanza
     * ProductoNoEncontradoException si no existe o
     * ProductoServiceUnavailableException si el servicio no responde.
     */
    ProductoInfo consultarProducto(String codigo);
}
