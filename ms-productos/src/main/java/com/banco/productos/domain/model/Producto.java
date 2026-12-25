package com.banco.productos.domain.model;

import com.banco.productos.domain.exception.BusinessValidationException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad de dominio: Producto Financiero
 * Contiene la lógica de negocio pura
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    private Long id;
    
    private String codigo;
    
    private String nombre;
    
    private TipoProducto tipo;
    
    private String descripcion;
    
    private BigDecimal tasaInteresAnual;
    
    private BigDecimal montoMinimo;
    
    private Moneda moneda;
    
    private EstadoProducto estado;
    
    private LocalDateTime fechaCreacion;
    
    private LocalDateTime fechaActualizacion;
    
    private Long version;

    /**
     * Valida las reglas de negocio del producto
     */
    public void validar() {
        validarCodigo();
        validarNombre();
        validarTasaInteres();
        validarMontoMinimo();
        validarMonedaPorTipo();
    }

    /**
     * Valida que el código no sea nulo ni vacío
     */
    private void validarCodigo() {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new BusinessValidationException("El código del producto es obligatorio");
        }
    }

    /**
     * Valida que el nombre no sea nulo ni vacío
     */
    private void validarNombre() {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new BusinessValidationException("El nombre del producto es obligatorio");
        }
    }

    /**
     * Valida que la tasa de interés esté entre 0 y 100
     */
    private void validarTasaInteres() {
        if (tasaInteresAnual == null) {
            throw new BusinessValidationException("La tasa de interés es obligatoria");
        }
        if (tasaInteresAnual.compareTo(BigDecimal.ZERO) < 0 || 
            tasaInteresAnual.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessValidationException(
                "La tasa de interés debe estar entre 0% y 100%");
        }
    }

    /**
     * Valida que el monto mínimo no sea negativo
     */
    private void validarMontoMinimo() {
        if (montoMinimo == null) {
            throw new BusinessValidationException("El monto mínimo es obligatorio");
        }
        if (montoMinimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessValidationException(
                "El monto mínimo no puede ser negativo");
        }
    }

    /**
     * Regla de negocio: USD solo permitido en Cuentas de Ahorro o CDT
     */
    private void validarMonedaPorTipo() {
        if (moneda == Moneda.USD && 
            tipo != TipoProducto.CUENTA_AHORROS && 
            tipo != TipoProducto.CDT) {
            throw new BusinessValidationException(
                "Los productos en USD solo pueden ser Cuentas de Ahorro o CDT");
        }
    }

    /**
     * Activa el producto
     */
    public void activar() {
        this.estado = EstadoProducto.ACTIVO;
    }

    /**
     * Desactiva el producto
     */
    public void desactivar() {
        this.estado = EstadoProducto.INACTIVO;
    }

    /**
     * Verifica si el producto está activo
     */
    public boolean isActivo() {
        return estado != null && estado.isActivo();
    }

    /**
     * Verifica si el producto está inactivo
     */
    public boolean isInactivo() {
        return estado != null && estado.isInactivo();
    }

    /**
     * Regla de negocio: No se puede actualizar un producto inactivo
     */
    public void validarActualizacion() {
        if (isInactivo()) {
            throw new BusinessValidationException(
                "No se puede actualizar un producto inactivo. " +
                "Debe reactivarlo primero con el endpoint PATCH /productos/" + codigo + "/activar");
        }
    }
}
