package com.banco.solicitudes.adapter.out.persistence.repository;

import com.banco.solicitudes.adapter.out.persistence.entity.SolicitudEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio JPA de solicitudes.
 */
@Repository
public interface SolicitudJpaRepository extends JpaRepository<SolicitudEntity, Long> {

    List<SolicitudEntity> findByNumeroDocumentoOrderByFechaCreacionDesc(String numeroDocumento);

    @Query("SELECT COUNT(s) > 0 FROM SolicitudEntity s " +
           "WHERE s.numeroDocumento = :documento " +
           "AND s.codigoProducto = :codigoProducto " +
           "AND s.estado = com.banco.solicitudes.domain.model.EstadoSolicitud.PENDIENTE")
    boolean existsPendiente(@Param("documento") String documento,
                            @Param("codigoProducto") String codigoProducto);

    /**
     * Rechaza en bloque las solicitudes pendientes de un producto
     * (evento de producto desactivado).
     */
    @Modifying
    @Query("UPDATE SolicitudEntity s " +
           "SET s.estado = com.banco.solicitudes.domain.model.EstadoSolicitud.RECHAZADA, " +
           "    s.motivoRechazo = :motivo, " +
           "    s.fechaActualizacion = :fecha " +
           "WHERE s.codigoProducto = :codigoProducto " +
           "AND s.estado = com.banco.solicitudes.domain.model.EstadoSolicitud.PENDIENTE")
    int rechazarPendientesPorProducto(@Param("codigoProducto") String codigoProducto,
                                      @Param("motivo") String motivo,
                                      @Param("fecha") LocalDateTime fecha);
}
