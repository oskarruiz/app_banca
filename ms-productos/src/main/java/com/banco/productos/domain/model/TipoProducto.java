package com.banco.productos.domain.model;

/**
 * Enum que representa los tipos de productos financieros disponibles
 */
public enum TipoProducto {
    CUENTA_AHORROS("Cuenta de Ahorros"),
    CUENTA_CORRIENTE("Cuenta Corriente"),
    CDT("Certificado de Depósito a Término"),
    TARJETA_CREDITO("Tarjeta de Crédito"),
    CREDITO_CONSUMO("Crédito de Consumo");

    private final String descripcion;

    TipoProducto(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
