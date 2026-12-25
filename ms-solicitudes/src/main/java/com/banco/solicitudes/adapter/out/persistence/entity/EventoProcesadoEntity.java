package com.banco.solicitudes.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad JPA para la tabla EVENTOS_PROCESADOS (idempotencia Kafka).
 */
@Entity
@Table(name = "EVENTOS_PROCESADOS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventoProcesadoEntity {

    @Id
    @Column(name = "EVENT_ID", length = 100)
    private String eventId;

    @Column(name = "TIPO_EVENTO", length = 100)
    private String tipoEvento;

    @Column(name = "FECHA_PROCESAMIENTO", nullable = false)
    private LocalDateTime fechaProcesamiento;
}
