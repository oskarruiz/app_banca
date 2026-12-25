package com.banco.solicitudes.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad de dominio: solicitud de apertura de un producto financiero.
 * Contiene la lógica de negocio pura.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Solicitud {

    private Long id;
    private String numeroDocumento;
    private String codigoProducto;
    private BigDecimal montoInicial;
    private Moneda moneda;
    private EstadoSolicitud estado;
    private String motivoRechazo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaAprobacion;
    private Long version;

    /**
     * Valida los datos mínimos de la solicitud.
     */
    public void validar() {
        if (numeroDocumento == null || numeroDocumento.isBlank()) {
            throw new IllegalArgumentException("El número de documento del cliente es obligatorio");
        }
        if (codigoProducto == null || codigoProducto.isBlank()) {
            throw new IllegalArgumentException("El código del producto es obligatorio");
        }
        if (montoInicial == null || montoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto inicial no puede ser negativo");
        }
        if (moneda == null) {
            throw new IllegalArgumentException("La moneda es obligatoria");
        }
    }

    /**
     * Deja la solicitud pendiente de aprobación por un asesor.
     */
    public void marcarPendiente() {
        this.estado = EstadoSolicitud.PENDIENTE;
        this.motivoRechazo = null;
    }

    /**
     * Rechaza la solicitud con un motivo claro para el cliente.
     */
    public void rechazar(String motivo) {
        this.estado = EstadoSolicitud.RECHAZADA;
        this.motivoRechazo = motivo;
    }

    /**
     * Aprueba la solicitud (acción del asesor).
     * Solo aplica sobre solicitudes pendientes.
     */
    public void aprobar() {
        if (!estado.isPendiente()) {
            throw new IllegalStateException(
                    "Solo se pueden aprobar solicitudes en estado PENDIENTE. " +
                    "Estado actual: " + estado);
        }
        this.estado = EstadoSolicitud.APROBADA;
        this.fechaAprobacion = LocalDateTime.now();
        this.motivoRechazo = null;
    }
}
