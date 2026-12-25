package com.banco.productos.adapter.out.persistence;

import com.banco.productos.adapter.out.persistence.entity.ProductoEntity;
import com.banco.productos.adapter.out.persistence.repository.ProductoJpaRepository;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import com.banco.productos.domain.port.out.ProductoRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Adaptador JPA que implementa el puerto de repositorio
 */
@Component
@RequiredArgsConstructor
public class ProductoJpaAdapter implements ProductoRepositoryPort {

    private final ProductoJpaRepository jpaRepository;

    @Override
    public Producto guardar(Producto producto) {
        ProductoEntity entity = toEntity(producto);
        ProductoEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) {
        return jpaRepository.findByCodigo(codigo)
                .map(this::toDomain);
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return jpaRepository.existsByCodigo(codigo);
    }

    @Override
    public Page<Producto> buscarConFiltros(TipoProducto tipo, EstadoProducto estado,
                                            BigDecimal tasaMin, BigDecimal tasaMax,
                                            Pageable pageable) {
        return jpaRepository.findWithFilters(tipo, estado, tasaMin, tasaMax, pageable)
                .map(this::toDomain);
    }

    @Override
    public void eliminar(Producto producto) {
        jpaRepository.deleteById(producto.getId());
    }

    // Mappers

    private ProductoEntity toEntity(Producto domain) {
        return ProductoEntity.builder()
                .id(domain.getId())
                .codigo(domain.getCodigo())
                .nombre(domain.getNombre())
                .tipo(domain.getTipo())
                .descripcion(domain.getDescripcion())
                .tasaInteresAnual(domain.getTasaInteresAnual())
                .montoMinimo(domain.getMontoMinimo())
                .moneda(domain.getMoneda())
                .estado(domain.getEstado())
                .fechaCreacion(domain.getFechaCreacion())
                .fechaActualizacion(domain.getFechaActualizacion())
                .version(domain.getVersion())
                .build();
    }

    private Producto toDomain(ProductoEntity entity) {
        return Producto.builder()
                .id(entity.getId())
                .codigo(entity.getCodigo())
                .nombre(entity.getNombre())
                .tipo(entity.getTipo())
                .descripcion(entity.getDescripcion())
                .tasaInteresAnual(entity.getTasaInteresAnual())
                .montoMinimo(entity.getMontoMinimo())
                .moneda(entity.getMoneda())
                .estado(entity.getEstado())
                .fechaCreacion(entity.getFechaCreacion())
                .fechaActualizacion(entity.getFechaActualizacion())
                .version(entity.getVersion())
                .build();
    }
}
