package com.banco.productos.adapter.in.rest;

import com.banco.productos.adapter.in.rest.dto.ProductoRequestDTO;
import com.banco.productos.adapter.in.rest.exception.GlobalExceptionHandler;
import com.banco.productos.adapter.in.rest.mapper.ProductoMapper;
import com.banco.productos.domain.exception.BusinessValidationException;
import com.banco.productos.domain.exception.DuplicateProductoException;
import com.banco.productos.domain.exception.ProductoNotFoundException;
import com.banco.productos.domain.model.EstadoProducto;
import com.banco.productos.domain.model.Moneda;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.model.TipoProducto;
import com.banco.productos.domain.port.in.ActualizarProductoUseCase;
import com.banco.productos.domain.port.in.ConsultarProductoUseCase;
import com.banco.productos.domain.port.in.CrearProductoUseCase;
import com.banco.productos.domain.port.in.DesactivarProductoUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests del controlador REST: códigos HTTP correctos
 * y mensajes claros en el manejo de errores.
 */
@WebMvcTest(controllers = ProductoController.class)
@Import({ProductoMapper.class, GlobalExceptionHandler.class})
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrearProductoUseCase crearProductoUseCase;

    @MockBean
    private ConsultarProductoUseCase consultarProductoUseCase;

    @MockBean
    private ActualizarProductoUseCase actualizarProductoUseCase;

    @MockBean
    private DesactivarProductoUseCase desactivarProductoUseCase;

    private Producto productoDominio() {
        return Producto.builder()
                .id(1L)
                .codigo("CA-001")
                .nombre("Cuenta de Ahorros Básica")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Cuenta tradicional")
                .tasaInteresAnual(new BigDecimal("1.50"))
                .montoMinimo(new BigDecimal("50000"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.ACTIVO)
                .fechaCreacion(LocalDateTime.now())
                .fechaActualizacion(LocalDateTime.now())
                .build();
    }

    private ProductoRequestDTO requestValido() {
        return ProductoRequestDTO.builder()
                .codigo("CA-001")
                .nombre("Cuenta de Ahorros Básica")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Cuenta tradicional")
                .tasaInteresAnual(new BigDecimal("1.50"))
                .montoMinimo(new BigDecimal("50000"))
                .moneda(Moneda.COP)
                .build();
    }

    @Test
    @DisplayName("POST /productos debe retornar 201 cuando el producto es válido")
    void crearProductoValido() throws Exception {
        when(crearProductoUseCase.crear(any(Producto.class))).thenReturn(productoDominio());

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("CA-001"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @DisplayName("POST /productos debe retornar 400 ante tasa inválida")
    void crearProductoConTasaInvalida() throws Exception {
        ProductoRequestDTO request = requestValido();
        request.setTasaInteresAnual(new BigDecimal("150"));

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /productos debe retornar 409 cuando el código ya existe")
    void crearProductoDuplicado() throws Exception {
        when(crearProductoUseCase.crear(any(Producto.class)))
                .thenThrow(new DuplicateProductoException("CA-001"));

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe un producto con el código 'CA-001'"));
    }

    @Test
    @DisplayName("GET /productos/{codigo} debe retornar 200 con el producto")
    void consultarProductoPorCodigo() throws Exception {
        when(consultarProductoUseCase.consultarPorCodigo("CA-001")).thenReturn(productoDominio());

        mockMvc.perform(get("/api/v1/productos/CA-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("CA-001"))
                .andExpect(jsonPath("$.tasaInteresAnual").value(1.50));
    }

    @Test
    @DisplayName("GET /productos/{codigo} debe retornar 404 cuando no existe")
    void consultarProductoInexistente() throws Exception {
        when(consultarProductoUseCase.consultarPorCodigo("XX-999"))
                .thenThrow(new ProductoNotFoundException("XX-999"));

        mockMvc.perform(get("/api/v1/productos/XX-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto con código 'XX-999' no encontrado"));
    }

    @Test
    @DisplayName("GET /productos debe retornar la página de resultados")
    void listarProductos() throws Exception {
        when(consultarProductoUseCase.listar(any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(productoDominio()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/productos")
                        .param("tipo", "CUENTA_AHORROS")
                        .param("estado", "ACTIVO")
                        .param("tasaMin", "0")
                        .param("tasaMax", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("PUT /productos/{codigo} debe retornar 400 si el producto está inactivo")
    void actualizarProductoInactivo() throws Exception {
        when(actualizarProductoUseCase.actualizar(eq("CA-001"), any(Producto.class)))
                .thenThrow(new BusinessValidationException(
                        "No se puede actualizar un producto inactivo. Debe reactivarlo primero."));

        mockMvc.perform(put("/api/v1/productos/CA-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "No se puede actualizar un producto inactivo. Debe reactivarlo primero."));
    }

    @Test
    @DisplayName("PATCH /productos/{codigo}/desactivar debe retornar 200")
    void desactivarProducto() throws Exception {
        Producto inactivo = productoDominio();
        inactivo.setEstado(EstadoProducto.INACTIVO);
        when(desactivarProductoUseCase.desactivar("CA-001")).thenReturn(inactivo);

        mockMvc.perform(patch("/api/v1/productos/CA-001/desactivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("INACTIVO"));
    }

    @Test
    @DisplayName("PATCH /productos/{codigo}/activar debe retornar 200")
    void activarProducto() throws Exception {
        when(desactivarProductoUseCase.activar("CA-001")).thenReturn(productoDominio());

        mockMvc.perform(patch("/api/v1/productos/CA-001/activar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }
}
