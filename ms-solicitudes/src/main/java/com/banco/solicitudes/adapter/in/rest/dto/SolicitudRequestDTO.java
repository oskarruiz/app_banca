package com.banco.solicitudes.adapter.in.rest.dto;

import com.banco.solicitudes.domain.model.Moneda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para crear una solicitud de apertura.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para crear una solicitud de apertura de producto")
public class SolicitudRequestDTO {

    @NotBlank(message = "El número de documento del cliente es obligatorio")
    @Size(max = 50)
    @Schema(description = "Número de documento del cliente", example = "1032456789")
    private String numeroDocumento;

    @NotBlank(message = "El código del producto es obligatorio")
    @Size(max = 50)
    @Schema(description = "Código del producto a abrir", example = "CA-001")
    private String codigoProducto;

    @NotNull(message = "El monto inicial es obligatorio")
    @DecimalMin(value = "0.0", message = "El monto inicial no puede ser negativo")
    @Schema(description = "Monto inicial con el que se abre el producto", example = "200000")
    private BigDecimal montoInicial;

    @NotNull(message = "La moneda es obligatoria")
    @Schema(description = "Moneda de la solicitud", example = "COP")
    private Moneda moneda;
}
