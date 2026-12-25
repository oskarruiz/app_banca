package com.banco.productos.adapter.in.rest.mapper;

import com.banco.productos.adapter.in.rest.dto.ProductoRequestDTO;
import com.banco.productos.adapter.in.rest.dto.ProductoResponseDTO;
import com.banco.productos.domain.model.Producto;
import org.springframework.stereotype.Component;

/**
 * Mapper entre DTOs y entidades de dominio
 */
@Component
public class ProductoMapper {

    public Producto toDomain(ProductoRequestDTO dto) {
        return Producto.builder()
                .codigo(dto.getCodigo())
                .nombre(dto.getNombre())
                .tipo(dto.getTipo())
                .descripcion(dto.getDescripcion())
                .tasaInteresAnual(dto.getTasaInteresAnual())
                .montoMinimo(dto.getMontoMinimo())
                .moneda(dto.getMoneda())
                .build();
    }

    public ProductoResponseDTO toResponseDTO(Producto producto) {
        return ProductoResponseDTO.builder()
                .id(producto.getId())
                .codigo(producto.getCodigo())
                .nombre(producto.getNombre())
                .tipo(producto.getTipo())
                .descripcion(producto.getDescripcion())
                .tasaInteresAnual(producto.getTasaInteresAnual())
                .montoMinimo(producto.getMontoMinimo())
                .moneda(producto.getMoneda())
                .estado(producto.getEstado())
                .fechaCreacion(producto.getFechaCreacion())
                .fechaActualizacion(producto.getFechaActualizacion())
                .build();
    }
}
