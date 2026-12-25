package com.banco.productos.adapter.in.rest;

import com.banco.productos.adapter.in.rest.dto.ProductoRequestDTO;
import com.banco.productos.adapter.in.rest.dto.ProductoResponseDTO;
import com.banco.productos.adapter.in.rest.mapper.ProductoMapper;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import com.banco.productos.domain.port.in.ActualizarProductoUseCase;
import com.banco.productos.domain.port.in.ConsultarProductoUseCase;
import com.banco.productos.domain.port.in.CrearProductoUseCase;
import com.banco.productos.domain.port.in.DesactivarProductoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Controlador REST para gestión de productos financieros
 */
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Productos", description = "API para gestión de productos financieros")
public class ProductoController {

    private final CrearProductoUseCase crearProductoUseCase;
    private final ConsultarProductoUseCase consultarProductoUseCase;
    private final ActualizarProductoUseCase actualizarProductoUseCase;
    private final DesactivarProductoUseCase desactivarProductoUseCase;
    private final ProductoMapper mapper;

    @PostMapping
    @Operation(summary = "Crear un nuevo producto", 
               description = "Registra un nuevo producto financiero en el catálogo")
    @ApiResponse(responseCode = "201", description = "Producto creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El código del producto ya existe")
    public ResponseEntity<ProductoResponseDTO> crear(
            @Valid @RequestBody ProductoRequestDTO request) {
        
        log.info("Recibida solicitud para crear producto: {}", request.getCodigo());
        
        Producto producto = mapper.toDomain(request);
        Producto productoCreado = crearProductoUseCase.crear(producto);
        ProductoResponseDTO response = mapper.toResponseDTO(productoCreado);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar producto por código",
               description = "Obtiene la información completa de un producto. Respuesta en caché.")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<ProductoResponseDTO> consultarPorCodigo(
            @Parameter(description = "Código único del producto") 
            @PathVariable String codigo) {
        
        log.info("Consultando producto: {}", codigo);
        
        Producto producto = consultarProductoUseCase.consultarPorCodigo(codigo);
        ProductoResponseDTO response = mapper.toResponseDTO(producto);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar productos con filtros",
               description = "Obtiene un listado paginado de productos con filtros opcionales")
    @ApiResponse(responseCode = "200", description = "Lista de productos")
    public ResponseEntity<Page<ProductoResponseDTO>> listar(
            @Parameter(description = "Tipo de producto") 
            @RequestParam(required = false) TipoProducto tipo,
            
            @Parameter(description = "Estado del producto")
            @RequestParam(required = false) EstadoProducto estado,
            
            @Parameter(description = "Tasa de interés mínima")
            @RequestParam(required = false) BigDecimal tasaMin,
            
            @Parameter(description = "Tasa de interés máxima")
            @RequestParam(required = false) BigDecimal tasaMax,
            
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Campo de ordenamiento (id, codigo, nombre, fechaCreacion)")
            @RequestParam(defaultValue = "id") String sort,
            
            @Parameter(description = "Dirección de ordenamiento (asc, desc)")
            @RequestParam(defaultValue = "desc") String direction) {
        
        log.info("Listando productos - tipo: {}, estado: {}, tasaMin: {}, tasaMax: {}", 
                tipo, estado, tasaMin, tasaMax);
        
        // Validar y sanitizar el campo de ordenamiento
        String sortField = sanitizeSortField(sort);
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
        
        // Crear Pageable manualmente con sort seguro
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, Sort.by(sortDirection, sortField));
        
        Page<Producto> productos = consultarProductoUseCase.listar(
                tipo, estado, tasaMin, tasaMax, pageable);
        
        Page<ProductoResponseDTO> response = productos.map(mapper::toResponseDTO);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Valida y sanitiza el campo de ordenamiento para evitar errores de SQL
     */
    private String sanitizeSortField(String sort) {
        if (sort == null || sort.isBlank() || "string".equalsIgnoreCase(sort)) {
            return "id";
        }
        
        // Lista blanca de campos permitidos para ordenamiento
        return switch (sort.toLowerCase()) {
            case "id" -> "id";
            case "codigo" -> "codigo";
            case "nombre" -> "nombre";
            case "tipo" -> "tipo";
            case "estado" -> "estado";
            case "tasainteresanual", "tasa" -> "tasaInteresAnual";
            case "montominimo", "monto" -> "montoMinimo";
            case "fechacreacion", "fecha" -> "fechaCreacion";
            case "fechaactualizacion" -> "fechaActualizacion";
            default -> "id"; // Por defecto ordenar por id
        };
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualizar un producto",
               description = "Actualiza la información de un producto existente. No se puede actualizar si está inactivo.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o producto inactivo")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @Parameter(description = "Código del producto a actualizar")
            @PathVariable String codigo,
            
            @Valid @RequestBody ProductoRequestDTO request) {
        
        log.info("Actualizando producto: {}", codigo);
        
        Producto productoActualizado = mapper.toDomain(request);
        Producto producto = actualizarProductoUseCase.actualizar(codigo, productoActualizado);
        ProductoResponseDTO response = mapper.toResponseDTO(producto);
        
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{codigo}/desactivar")
    @Operation(summary = "Desactivar un producto",
               description = "Marca un producto como inactivo. Publica evento a Kafka.")
    @ApiResponse(responseCode = "200", description = "Producto desactivado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<ProductoResponseDTO> desactivar(
            @Parameter(description = "Código del producto a desactivar")
            @PathVariable String codigo) {
        
        log.info("Desactivando producto: {}", codigo);
        
        Producto producto = desactivarProductoUseCase.desactivar(codigo);
        ProductoResponseDTO response = mapper.toResponseDTO(producto);
        
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{codigo}/activar")
    @Operation(summary = "Activar un producto",
               description = "Reactiva un producto inactivo")
    @ApiResponse(responseCode = "200", description = "Producto activado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<ProductoResponseDTO> activar(
            @Parameter(description = "Código del producto a activar")
            @PathVariable String codigo) {
        
        log.info("Activando producto: {}", codigo);
        
        Producto producto = desactivarProductoUseCase.activar(codigo);
        ProductoResponseDTO response = mapper.toResponseDTO(producto);
        
        return ResponseEntity.ok(response);
    }
}
