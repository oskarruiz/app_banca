package com.banco.solicitudes.domain.model;

/**
 * Estados por los que pasa una solicitud de apertura.
 */
public enum EstadoSolicitud {
    PENDIENTE,
    APROBADA,
    RECHAZADA;

    public boolean isPendiente() {
        return this == PENDIENTE;
    }
}
