package com.banco.productos.domain.exception;

/**
 * Excepción para errores de validación de reglas de negocio
 */
public class BusinessValidationException extends RuntimeException {
    
    public BusinessValidationException(String message) {
        super(message);
    }
    
    public BusinessValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
