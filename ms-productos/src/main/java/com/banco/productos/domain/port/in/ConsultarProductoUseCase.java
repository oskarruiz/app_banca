package com.banco.productos.domain.port.in;

import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

/**
 * Puerto de entrada: Consultar productos
 */
public interface ConsultarProductoUseCase {
    
    Producto consultarPorCodigo(String codigo);
    
    Page<Producto> listar(TipoProducto tipo, EstadoProducto estado, 
                          BigDecimal tasaMin, BigDecimal tasaMax, 
                          Pageable pageable);
}
