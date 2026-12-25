package com.banco.solicitudes.domain.exception;

/**
 * El microservicio de productos no responde. La solicitud NO se
 * aprueba por error ni se pierde: se le indica al cliente que
 * intente más tarde (HTTP 503 con mensaje claro).
 */
public class ProductoServiceUnavailableException extends RuntimeException {

    public ProductoServiceUnavailableException(Throwable cause) {
        super("El servicio de productos no está disponible en este momento. "
                + "Por favor, intente nuevamente en unos minutos.", cause);
    }
}
