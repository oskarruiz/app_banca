package com.banco.solicitudes.domain.exception;

/**
 * Solicitud no encontrada por identificador.
 */
public class SolicitudNotFoundException extends RuntimeException {

    public SolicitudNotFoundException(Long id) {
        super("Solicitud con id '" + id + "' no encontrada");
    }
}
