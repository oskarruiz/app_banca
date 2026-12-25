package com.banco.solicitudes.domain.exception;

/**
 * El producto referenciado por la solicitud no existe en el
 * microservicio de productos.
 */
public class ProductoNoEncontradoException extends RuntimeException {

    public ProductoNoEncontradoException(String codigo) {
        super("El producto con código '" + codigo + "' no existe");
    }
}
