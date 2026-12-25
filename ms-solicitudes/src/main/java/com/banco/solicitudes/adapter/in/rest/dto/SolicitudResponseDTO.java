package com.banco.solicitudes.adapter.in.rest.dto;

import com.banco.solicitudes.domain.model.EstadoSolicitud;
import com.banco.solicitudes.domain.model.Moneda;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta de una solicitud.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información de una solicitud de apertura")
public class SolicitudResponseDTO {

    @Schema(description = "Identificador de la solicitud", example = "1")
    private Long id;

    @Schema(description = "Documento del cliente", example = "1032456789")
    private String numeroDocumento;

    @Schema(description = "Código del producto solicitado", example = "CA-001")
    private String codigoProducto;

    @Schema(description = "Monto inicial", example = "200000")
    private BigDecimal montoInicial;

    @Schema(description = "Moneda de la solicitud", example = "COP")
    private Moneda moneda;

    @Schema(description = "Estado de la solicitud", example = "PENDIENTE")
    private EstadoSolicitud estado;

    @Schema(description = "Motivo del rechazo, cuando aplica")
    private String motivoRechazo;

    @Schema(description = "Fecha de creación")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha de aprobación")
    private LocalDateTime fechaAprobacion;
}
