package com.banco.productos.domain.exception;

/**
 * Excepción cuando no se encuentra un producto
 */
public class ProductoNotFoundException extends RuntimeException {
    
    public ProductoNotFoundException(String codigo) {
        super("Producto con código '" + codigo + "' no encontrado");
    }
}
