package com.banco.productos.adapter.out.persistence.repository;

import com.banco.productos.adapter.out.persistence.entity.ProductoEntity;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.TipoProducto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Repositorio JPA para ProductoEntity
 */
@Repository
public interface ProductoJpaRepository extends JpaRepository<ProductoEntity, Long> {

    Optional<ProductoEntity> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("SELECT p FROM ProductoEntity p WHERE " +
           "(:tipo IS NULL OR p.tipo = :tipo) AND " +
           "(:estado IS NULL OR p.estado = :estado) AND " +
           "(:tasaMin IS NULL OR p.tasaInteresAnual >= :tasaMin) AND " +
           "(:tasaMax IS NULL OR p.tasaInteresAnual <= :tasaMax)")
    Page<ProductoEntity> findWithFilters(
            @Param("tipo") TipoProducto tipo,
            @Param("estado") EstadoProducto estado,
            @Param("tasaMin") BigDecimal tasaMin,
            @Param("tasaMax") BigDecimal tasaMax,
            Pageable pageable);
}
