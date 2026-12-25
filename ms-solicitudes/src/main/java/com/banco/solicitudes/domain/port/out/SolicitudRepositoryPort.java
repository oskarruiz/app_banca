package com.banco.solicitudes.domain.port.out;

import com.banco.solicitudes.domain.model.Solicitud;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia de solicitudes.
 */
public interface SolicitudRepositoryPort {

    Solicitud guardar(Solicitud solicitud);

    Optional<Solicitud> buscarPorId(Long id);

    List<Solicitud> buscarPorCliente(String numeroDocumento);

    boolean existePendientePorClienteYProducto(String numeroDocumento, String codigoProducto);

    int rechazarPendientesPorProducto(String codigoProducto, String motivo);
}
