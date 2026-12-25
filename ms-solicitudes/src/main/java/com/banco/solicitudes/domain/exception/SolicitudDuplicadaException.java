package com.banco.solicitudes.domain.exception;

/**
 * El cliente ya tiene una solicitud pendiente del mismo producto.
 */
public class SolicitudDuplicadaException extends RuntimeException {

    public SolicitudDuplicadaException(String documento, String codigoProducto) {
        super("El cliente con documento '" + documento
                + "' ya tiene una solicitud pendiente del producto '" + codigoProducto + "'");
    }
}
