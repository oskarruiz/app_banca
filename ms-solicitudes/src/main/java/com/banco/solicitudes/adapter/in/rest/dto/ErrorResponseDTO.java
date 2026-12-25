package com.banco.solicitudes.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de errores con mensajes claros.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estructura de respuesta para errores")
public class ErrorResponseDTO {

    @Schema(description = "Timestamp del error")
    private LocalDateTime timestamp;

    @Schema(description = "Código HTTP", example = "503")
    private int status;

    @Schema(description = "Tipo de error", example = "Service Unavailable")
    private String error;

    @Schema(description = "Mensaje claro para el cliente")
    private String message;

    @Schema(description = "Path de la petición")
    private String path;

    @Schema(description = "Errores de validación por campo")
    private List<String> validationErrors;

    public static ErrorResponseDTO of(int status, String error, String message, String path) {
        return ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .build();
    }
}
