package com.banco.solicitudes.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Modelo de dominio con la información del producto que este
 * microservicio necesita del microservicio de productos (REST).
 * El dominio no depende de DTOs de transporte.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoInfo {

    private String codigo;
    private boolean activo;
    private Moneda moneda;
    private BigDecimal montoMinimo;
}
