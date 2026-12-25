package com.banco.solicitudes.adapter.in.rest.exception;

import com.banco.solicitudes.adapter.in.rest.dto.ErrorResponseDTO;
import com.banco.solicitudes.domain.exception.ProductoNoEncontradoException;
import com.banco.solicitudes.domain.exception.ProductoServiceUnavailableException;
import com.banco.solicitudes.domain.exception.SolicitudDuplicadaException;
import com.banco.solicitudes.domain.exception.SolicitudNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Manejador global de errores con mensajes claros y códigos HTTP
 * correctos.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(SolicitudNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> solicitudNoEncontrada(
            SolicitudNotFoundException ex, HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> productoNoEncontrado(
            ProductoNoEncontradoException ex, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Microservicio de productos caído: la solicitud no se aprueba por
     * error ni se pierde; el cliente recibe 503 con un mensaje claro
     * para reintentar más tarde.
     */
    @ExceptionHandler(ProductoServiceUnavailableException.class)
    public ResponseEntity<ErrorResponseDTO> productosNoDisponible(
            ProductoServiceUnavailableException ex, HttpServletRequest request) {
        log.error("Microservicio de productos no disponible", ex);
        return responder(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request);
    }

    @ExceptionHandler(SolicitudDuplicadaException.class)
    public ResponseEntity<ErrorResponseDTO> solicitudDuplicada(
            SolicitudDuplicadaException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDTO> estadoInvalido(
            IllegalStateException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> argumentoInvalido(
            IllegalArgumentException ex, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> validacionDeCampos(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<String> errores = ex.getBindingResult().getFieldErrors()
                .stream().map(FieldError::getDefaultMessage).toList();

        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(java.time.LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message("Error de validación en los datos enviados")
                .path(request.getRequestURI())
                .validationErrors(errores)
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> errorInesperado(
            Exception ex, HttpServletRequest request) {
        log.error("Error inesperado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ha ocurrido un error inesperado. Por favor, intente nuevamente más tarde.",
                request);
    }

    private ResponseEntity<ErrorResponseDTO> responder(HttpStatus estado, String mensaje,
                                                      HttpServletRequest request) {
        return ResponseEntity.status(estado).body(ErrorResponseDTO.of(
                estado.value(), estado.getReasonPhrase(), mensaje, request.getRequestURI()));
    }
}
