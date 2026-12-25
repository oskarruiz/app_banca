package com.banco.productos.domain.model;

/**
 * Enum que representa el estado de un producto
 */
public enum EstadoProducto {
    ACTIVO("Activo"),
    INACTIVO("Inactivo");

    private final String descripcion;

    EstadoProducto(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isActivo() {
        return this == ACTIVO;
    }

    public boolean isInactivo() {
        return this == INACTIVO;
    }
}
