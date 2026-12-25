package com.banco.solicitudes.adapter.out.persistence.repository;

import com.banco.solicitudes.adapter.out.persistence.entity.EventoProcesadoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA de eventos procesados (idempotencia).
 */
@Repository
public interface EventoProcesadoJpaRepository extends JpaRepository<EventoProcesadoEntity, String> {
}
