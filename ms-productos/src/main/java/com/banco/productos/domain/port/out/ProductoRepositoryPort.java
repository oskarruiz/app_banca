package com.banco.productos.domain.port.out;

import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Puerto de salida: Repositorio de productos
 */
public interface ProductoRepositoryPort {
    
    Producto guardar(Producto producto);
    
    Optional<Producto> buscarPorCodigo(String codigo);
    
    boolean existePorCodigo(String codigo);
    
    Page<Producto> buscarConFiltros(TipoProducto tipo, EstadoProducto estado,
                                     BigDecimal tasaMin, BigDecimal tasaMax,
                                     Pageable pageable);
    
    void eliminar(Producto producto);
}
