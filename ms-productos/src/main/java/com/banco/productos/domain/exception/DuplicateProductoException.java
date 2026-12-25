package com.banco.productos.domain.exception;

/**
 * Excepción cuando se intenta crear un producto con código duplicado
 */
public class DuplicateProductoException extends RuntimeException {
    
    public DuplicateProductoException(String codigo) {
        super("Ya existe un producto con el código '" + codigo + "'");
    }
}
