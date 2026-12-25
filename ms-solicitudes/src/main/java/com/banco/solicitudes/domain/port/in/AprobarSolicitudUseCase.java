package com.banco.solicitudes.domain.port.in;

import com.banco.solicitudes.domain.model.Solicitud;

/**
 * Puerto de entrada: aprobar una solicitud pendiente (acción del asesor).
 */
public interface AprobarSolicitudUseCase {
    Solicitud aprobar(Long id);
}
