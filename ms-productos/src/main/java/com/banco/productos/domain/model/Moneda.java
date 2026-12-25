package com.banco.productos.domain.model;

/**
 * Enum que representa las monedas soportadas
 */
public enum Moneda {
    COP("Peso Colombiano"),
    USD("Dólar Estadounidense");

    private final String descripcion;

    Moneda(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
