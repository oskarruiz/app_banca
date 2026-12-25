package com.banco.solicitudes.adapter.in.rest.mapper;

import com.banco.solicitudes.adapter.in.rest.dto.SolicitudRequestDTO;
import com.banco.solicitudes.adapter.in.rest.dto.SolicitudResponseDTO;
import com.banco.solicitudes.domain.model.Solicitud;
import org.springframework.stereotype.Component;

/**
 * Mapper entre DTOs REST y modelo de dominio.
 */
@Component
public class SolicitudMapper {

    public Solicitud toDomain(SolicitudRequestDTO dto) {
        return Solicitud.builder()
                .numeroDocumento(dto.getNumeroDocumento())
                .codigoProducto(dto.getCodigoProducto())
                .montoInicial(dto.getMontoInicial())
                .moneda(dto.getMoneda())
                .build();
    }

    public SolicitudResponseDTO toResponseDTO(Solicitud solicitud) {
        return SolicitudResponseDTO.builder()
                .id(solicitud.getId())
                .numeroDocumento(solicitud.getNumeroDocumento())
                .codigoProducto(solicitud.getCodigoProducto())
                .montoInicial(solicitud.getMontoInicial())
                .moneda(solicitud.getMoneda())
                .estado(solicitud.getEstado())
                .motivoRechazo(solicitud.getMotivoRechazo())
                .fechaCreacion(solicitud.getFechaCreacion())
                .fechaAprobacion(solicitud.getFechaAprobacion())
                .build();
    }
}
