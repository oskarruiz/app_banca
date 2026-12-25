package com.banco.solicitudes.domain.port.in;

import com.banco.solicitudes.domain.model.Solicitud;

/**
 * Puerto de entrada: crear una solicitud de apertura.
 */
public interface CrearSolicitudUseCase {
    Solicitud crear(Solicitud solicitud);
}
