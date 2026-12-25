package com.banco.productos.adapter.in.rest.dto;

import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Moneda;
import com.banco.productos.domain.model.TipoProducto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para productos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información completa de un producto financiero")
public class ProductoResponseDTO {

    @Schema(description = "ID interno del producto", example = "1")
    private Long id;

    @Schema(description = "Código único del producto", example = "CA-001")
    private String codigo;

    @Schema(description = "Nombre del producto", example = "Cuenta de Ahorros Premium")
    private String nombre;

    @Schema(description = "Tipo de producto", example = "CUENTA_AHORROS")
    private TipoProducto tipo;

    @Schema(description = "Descripción detallada")
    private String descripcion;

    @Schema(description = "Tasa de interés anual (%)", example = "2.5")
    private BigDecimal tasaInteresAnual;

    @Schema(description = "Monto mínimo de apertura", example = "500000")
    private BigDecimal montoMinimo;

    @Schema(description = "Moneda", example = "COP")
    private Moneda moneda;

    @Schema(description = "Estado del producto", example = "ACTIVO")
    private EstadoProducto estado;

    @Schema(description = "Fecha de creación")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha de última actualización")
    private LocalDateTime fechaActualizacion;
}
