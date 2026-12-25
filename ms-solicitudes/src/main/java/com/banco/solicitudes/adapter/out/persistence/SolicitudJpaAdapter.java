package com.banco.solicitudes.adapter.out.persistence;

import com.banco.solicitudes.adapter.out.persistence.entity.EventoProcesadoEntity;
import com.banco.solicitudes.adapter.out.persistence.entity.SolicitudEntity;
import com.banco.solicitudes.adapter.out.persistence.repository.EventoProcesadoJpaRepository;
import com.banco.solicitudes.adapter.out.persistence.repository.SolicitudJpaRepository;
import com.banco.solicitudes.domain.model.Solicitud;
import com.banco.solicitudes.domain.port.out.EventoProcesadoPort;
import com.banco.solicitudes.domain.port.out.SolicitudRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA que implementa los puertos de persistencia de
 * solicitudes y de eventos procesados (idempotencia).
 */
@Component
@RequiredArgsConstructor
public class SolicitudJpaAdapter implements SolicitudRepositoryPort, EventoProcesadoPort {

    private final SolicitudJpaRepository solicitudes;
    private final EventoProcesadoJpaRepository eventos;

    @Override
    public Solicitud guardar(Solicitud solicitud) {
        SolicitudEntity entity = toEntity(solicitud);
        return toDomain(solicitudes.save(entity));
    }

    @Override
    public Optional<Solicitud> buscarPorId(Long id) {
        return solicitudes.findById(id).map(this::toDomain);
    }

    @Override
    public List<Solicitud> buscarPorCliente(String numeroDocumento) {
        return solicitudes.findByNumeroDocumentoOrderByFechaCreacionDesc(numeroDocumento)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existePendientePorClienteYProducto(String numeroDocumento, String codigoProducto) {
        return solicitudes.existsPendiente(numeroDocumento, codigoProducto);
    }

    @Override
    public int rechazarPendientesPorProducto(String codigoProducto, String motivo) {
        return solicitudes.rechazarPendientesPorProducto(codigoProducto, motivo, LocalDateTime.now());
    }

    @Override
    public boolean yaProcesado(String eventId) {
        return eventos.existsById(eventId);
    }

    @Override
    public void registrar(String eventId, String tipoEvento) {
        eventos.save(EventoProcesadoEntity.builder()
                .eventId(eventId)
                .tipoEvento(tipoEvento)
                .fechaProcesamiento(LocalDateTime.now())
                .build());
    }

    private SolicitudEntity toEntity(Solicitud domain) {
        return SolicitudEntity.builder()
                .id(domain.getId())
                .numeroDocumento(domain.getNumeroDocumento())
                .codigoProducto(domain.getCodigoProducto())
                .montoInicial(domain.getMontoInicial())
                .moneda(domain.getMoneda())
                .estado(domain.getEstado())
                .motivoRechazo(domain.getMotivoRechazo())
                .fechaCreacion(domain.getFechaCreacion())
                .fechaActualizacion(domain.getFechaActualizacion())
                .fechaAprobacion(domain.getFechaAprobacion())
                .version(domain.getVersion())
                .build();
    }

    private Solicitud toDomain(SolicitudEntity entity) {
        return Solicitud.builder()
                .id(entity.getId())
                .numeroDocumento(entity.getNumeroDocumento())
                .codigoProducto(entity.getCodigoProducto())
                .montoInicial(entity.getMontoInicial())
                .moneda(entity.getMoneda())
                .estado(entity.getEstado())
                .motivoRechazo(entity.getMotivoRechazo())
                .fechaCreacion(entity.getFechaCreacion())
                .fechaActualizacion(entity.getFechaActualizacion())
                .fechaAprobacion(entity.getFechaAprobacion())
                .version(entity.getVersion())
                .build();
    }
}
