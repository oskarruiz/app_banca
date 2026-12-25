package com.banco.productos.adapter.in.rest.dto;

import com.banco.productos.domain.model.Moneda;
import com.banco.productos.domain.model.TipoProducto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para crear/actualizar productos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para crear o actualizar un producto financiero")
public class ProductoRequestDTO {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 50, message = "El código no puede exceder 50 caracteres")
    @Schema(description = "Código único del producto", example = "CA-001")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200, message = "El nombre no puede exceder 200 caracteres")
    @Schema(description = "Nombre del producto", example = "Cuenta de Ahorros Premium")
    private String nombre;

    @NotNull(message = "El tipo de producto es obligatorio")
    @Schema(description = "Tipo de producto financiero", example = "CUENTA_AHORROS")
    private TipoProducto tipo;

    @Size(max = 1000, message = "La descripción no puede exceder 1000 caracteres")
    @Schema(description = "Descripción detallada del producto")
    private String descripcion;

    @NotNull(message = "La tasa de interés es obligatoria")
    @DecimalMin(value = "0.0", message = "La tasa de interés no puede ser negativa")
    @DecimalMax(value = "100.0", message = "La tasa de interés no puede exceder 100%")
    @Digits(integer = 3, fraction = 2, message = "La tasa debe tener máximo 3 enteros y 2 decimales")
    @Schema(description = "Tasa de interés anual en porcentaje", example = "2.5")
    private BigDecimal tasaInteresAnual;

    @NotNull(message = "El monto mínimo es obligatorio")
    @DecimalMin(value = "0.0", message = "El monto mínimo no puede ser negativo")
    @Digits(integer = 13, fraction = 2, message = "El monto debe tener máximo 13 enteros y 2 decimales")
    @Schema(description = "Monto mínimo requerido para apertura", example = "500000")
    private BigDecimal montoMinimo;

    @NotNull(message = "La moneda es obligatoria")
    @Schema(description = "Moneda del producto", example = "COP")
    private Moneda moneda;
}
