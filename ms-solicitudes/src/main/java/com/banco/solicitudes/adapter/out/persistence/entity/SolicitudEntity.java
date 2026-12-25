package com.banco.solicitudes.adapter.out.persistence.entity;

import com.banco.solicitudes.domain.model.EstadoSolicitud;
import com.banco.solicitudes.domain.model.Moneda;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA para la tabla SOLICITUDES.
 */
@Entity
@Table(name = "SOLICITUDES")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "solicitudes_seq")
    @SequenceGenerator(name = "solicitudes_seq", sequenceName = "SOLICITUDES_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "NUMERO_DOCUMENTO", nullable = false, length = 50)
    private String numeroDocumento;

    @Column(name = "CODIGO_PRODUCTO", nullable = false, length = 50)
    private String codigoProducto;

    @Column(name = "MONTO_INICIAL", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoInicial;

    @Enumerated(EnumType.STRING)
    @Column(name = "MONEDA", nullable = false, length = 3)
    private Moneda moneda;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false, length = 20)
    private EstadoSolicitud estado;

    @Column(name = "MOTIVO_RECHAZO", length = 500)
    private String motivoRechazo;

    @Column(name = "FECHA_CREACION", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "FECHA_ACTUALIZACION", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "FECHA_APROBACION")
    private LocalDateTime fechaAprobacion;

    @Version
    @Column(name = "VERSION")
    private Long version;

    @PrePersist
    void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}
