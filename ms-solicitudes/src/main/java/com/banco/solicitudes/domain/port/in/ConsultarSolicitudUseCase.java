package com.banco.solicitudes.domain.port.in;

import com.banco.solicitudes.domain.model.Solicitud;

import java.util.List;

/**
 * Puerto de entrada: consultar solicitudes.
 */
public interface ConsultarSolicitudUseCase {

    Solicitud consultarPorId(Long id);

    List<Solicitud> listarPorCliente(String numeroDocumento);
}
