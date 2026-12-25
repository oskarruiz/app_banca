package com.banco.productos.application.service;

import com.banco.productos.domain.exception.DuplicateProductoException;
import com.banco.productos.domain.exception.ProductoNotFoundException;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import com.banco.productos.domain.port.in.*;
import com.banco.productos.domain.port.out.EventPublisherPort;
import com.banco.productos.domain.port.out.ProductoRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Servicio de aplicación que implementa todos los casos de uso de productos
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProductoService implements 
        CrearProductoUseCase,
        ConsultarProductoUseCase,
        ActualizarProductoUseCase,
        DesactivarProductoUseCase {

    private final ProductoRepositoryPort repositorio;
    private final EventPublisherPort eventPublisher;

    @Override
    public Producto crear(Producto producto) {
        log.debug("Creando producto con código: {}", producto.getCodigo());
        
        // Validar que no exista el código
        if (repositorio.existePorCodigo(producto.getCodigo())) {
            throw new DuplicateProductoException(producto.getCodigo());
        }
        
        // Validar reglas de negocio
        producto.validar();
        
        // Establecer valores por defecto
        producto.setEstado(EstadoProducto.ACTIVO);
        producto.setFechaCreacion(LocalDateTime.now());
        producto.setFechaActualizacion(LocalDateTime.now());
        producto.setVersion(0L);
        
        Producto productoGuardado = repositorio.guardar(producto);
        
        log.info("Producto creado exitosamente: {}", productoGuardado.getCodigo());
        return productoGuardado;
    }

    @Override
    @Cacheable(value = "productos", key = "#codigo")
    public Producto consultarPorCodigo(String codigo) {
        log.debug("Consultando producto por código: {}", codigo);
        
        return repositorio.buscarPorCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException(codigo));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Producto> listar(TipoProducto tipo, EstadoProducto estado,
                                  BigDecimal tasaMin, BigDecimal tasaMax,
                                  Pageable pageable) {
        log.debug("Listando productos - tipo: {}, estado: {}, tasaMin: {}, tasaMax: {}",
                tipo, estado, tasaMin, tasaMax);
        
        return repositorio.buscarConFiltros(tipo, estado, tasaMin, tasaMax, pageable);
    }

    @Override
    @CacheEvict(value = "productos", key = "#codigo")
    public Producto actualizar(String codigo, Producto productoActualizado) {
        log.debug("Actualizando producto: {}", codigo);
        
        Producto productoExistente = repositorio.buscarPorCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException(codigo));
        
        // Validar que no esté inactivo
        productoExistente.validarActualizacion();
        
        // Actualizar campos (el código NO se puede modificar)
        productoExistente.setNombre(productoActualizado.getNombre());
        productoExistente.setTipo(productoActualizado.getTipo());
        productoExistente.setDescripcion(productoActualizado.getDescripcion());
        productoExistente.setTasaInteresAnual(productoActualizado.getTasaInteresAnual());
        productoExistente.setMontoMinimo(productoActualizado.getMontoMinimo());
        productoExistente.setMoneda(productoActualizado.getMoneda());
        productoExistente.setFechaActualizacion(LocalDateTime.now());
        
        // Validar reglas de negocio con los nuevos valores
        productoExistente.validar();
        
        Producto productoGuardado = repositorio.guardar(productoExistente);
        
        log.info("Producto actualizado exitosamente: {}", codigo);
        return productoGuardado;
    }

    @Override
    @CacheEvict(value = "productos", key = "#codigo")
    public Producto desactivar(String codigo) {
        log.debug("Desactivando producto: {}", codigo);
        
        Producto producto = repositorio.buscarPorCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException(codigo));
        
        if (producto.isInactivo()) {
            log.warn("El producto {} ya está inactivo", codigo);
            return producto;
        }
        
        producto.desactivar();
        producto.setFechaActualizacion(LocalDateTime.now());
        
        Producto productoGuardado = repositorio.guardar(producto);
        
        // Publicar evento de producto desactivado
        eventPublisher.publicarProductoDesactivado(productoGuardado);
        
        log.info("Producto desactivado exitosamente: {}", codigo);
        return productoGuardado;
    }

    @Override
    @CacheEvict(value = "productos", key = "#codigo")
    public Producto activar(String codigo) {
        log.debug("Activando producto: {}", codigo);
        
        Producto producto = repositorio.buscarPorCodigo(codigo)
                .orElseThrow(() -> new ProductoNotFoundException(codigo));
        
        if (producto.isActivo()) {
            log.warn("El producto {} ya está activo", codigo);
            return producto;
        }
        
        producto.activar();
        producto.setFechaActualizacion(LocalDateTime.now());
        
        Producto productoGuardado = repositorio.guardar(producto);
        
        log.info("Producto activado exitosamente: {}", codigo);
        return productoGuardado;
    }
}
