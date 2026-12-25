package com.banco.solicitudes.application.service;

import com.banco.solicitudes.domain.exception.ProductoNoEncontradoException;
import com.banco.solicitudes.domain.exception.ProductoServiceUnavailableException;
import com.banco.solicitudes.domain.exception.SolicitudDuplicadaException;
import com.banco.solicitudes.domain.exception.SolicitudNotFoundException;
import com.banco.solicitudes.domain.model.ProductoInfo;
import com.banco.solicitudes.domain.model.Solicitud;
import com.banco.solicitudes.domain.port.in.AprobarSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.ConsultarSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.CrearSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.RechazarPorProductoDesactivadoUseCase;
import com.banco.solicitudes.domain.port.out.ProductoClientPort;
import com.banco.solicitudes.domain.port.out.SolicitudRepositoryPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de aplicación: orquesta los casos de uso de solicitudes,
 * incluida la validación contra el microservicio de productos (REST)
 * protegida con Circuit Breaker y reintentos (Resilience4j).
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SolicitudService implements
        CrearSolicitudUseCase,
        AprobarSolicitudUseCase,
        ConsultarSolicitudUseCase,
        RechazarPorProductoDesactivadoUseCase {

    private final SolicitudRepositoryPort repositorio;
    private final ProductoClientPort productoClient;

    @Override
    public Solicitud crear(Solicitud solicitud) {
        log.debug("Creando solicitud para cliente {} y producto {}",
                solicitud.getNumeroDocumento(), solicitud.getCodigoProducto());

        solicitud.validar();

        // Regla: un cliente no puede tener dos solicitudes pendientes
        // del mismo producto.
        if (repositorio.existePendientePorClienteYProducto(
                solicitud.getNumeroDocumento(), solicitud.getCodigoProducto())) {
            throw new SolicitudDuplicadaException(
                    solicitud.getNumeroDocumento(), solicitud.getCodigoProducto());
        }

        // Comunicación directa REST con el microservicio de productos,
        // con circuit breaker y reintentos. Si el servicio está caído,
        // el fallback lanza ProductoServiceUnavailableException y la
        // solicitud NO se aprueba ni se pierde: el cliente recibe 503.
        ProductoInfo producto = validarProductoConResiliencia(solicitud.getCodigoProducto());

        // Validaciones contra el producto: existencia, estado activo,
        // moneda coincidente y monto inicial >= monto mínimo.
        if (!producto.isActivo()) {
            log.info("Solicitud rechazada: producto {} inactivo", producto.getCodigo());
            solicitud.rechazar("El producto está inactivo y no admite nuevas solicitudes");
            return repositorio.guardar(prepararParaGuardar(solicitud));
        }

        if (producto.getMoneda() != solicitud.getMoneda()) {
            log.info("Solicitud rechazada: moneda {} distinta de la del producto {}",
                    solicitud.getMoneda(), producto.getMoneda());
            solicitud.rechazar("La moneda de la solicitud no coincide con la del producto");
            return repositorio.guardar(prepararParaGuardar(solicitud));
        }

        if (solicitud.getMontoInicial().compareTo(producto.getMontoMinimo()) < 0) {
            log.info("Solicitud rechazada: monto {} menor que el mínimo {}",
                    solicitud.getMontoInicial(), producto.getMontoMinimo());
            solicitud.rechazar("El monto inicial no cubre el monto mínimo de apertura");
            return repositorio.guardar(prepararParaGuardar(solicitud));
        }

        solicitud.marcarPendiente();
        Solicitud guardada = repositorio.guardar(prepararParaGuardar(solicitud));
        log.info("Solicitud creada en estado PENDIENTE con id {}", guardada.getId());
        return guardada;
    }

    @Override
    public Solicitud aprobar(Long id) {
        log.debug("Aprobando solicitud {}", id);

        Solicitud solicitud = repositorio.buscarPorId(id)
                .orElseThrow(() -> new SolicitudNotFoundException(id));

        solicitud.aprobar();
        solicitud.setFechaActualizacion(LocalDateTime.now());
        Solicitud aprobada = repositorio.guardar(solicitud);

        log.info("Solicitud {} aprobada", id);
        return aprobada;
    }

    @Override
    @Transactional(readOnly = true)
    public Solicitud consultarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new SolicitudNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Solicitud> listarPorCliente(String numeroDocumento) {
        return repositorio.buscarPorCliente(numeroDocumento);
    }

    @Override
    public int rechazarPendientesPorProducto(String codigoProducto, String motivo) {
        int actualizadas = repositorio.rechazarPendientesPorProducto(codigoProducto, motivo);
        log.info("Evento producto desactivado: {} solicitudes pendientes rechazadas para {}",
                actualizadas, codigoProducto);
        return actualizadas;
    }

    /**
     * Llamada REST protegida: reintenta ante errores transitorios y
     * abre el circuito si el microservicio de productos sigue fallando.
     */
    @Retry(name = "productoService")
    @CircuitBreaker(name = "productoService", fallbackMethod = "fallbackProducto")
    ProductoInfo validarProductoConResiliencia(String codigoProducto) {
        return productoClient.consultarProducto(codigoProducto);
    }

    /**
     * Fallback del circuit breaker: respuesta clara para el cliente.
     */
    ProductoInfo fallbackProducto(String codigoProducto, Throwable t) {
        log.error("Microservicio de productos no disponible al validar el producto {}: {}",
                codigoProducto, t.getMessage());
        throw new ProductoServiceUnavailableException(t);
    }

    private Solicitud prepararParaGuardar(Solicitud solicitud) {
        if (solicitud.getFechaCreacion() == null) {
            solicitud.setFechaCreacion(LocalDateTime.now());
        }
        solicitud.setFechaActualizacion(LocalDateTime.now());
        return solicitud;
    }
}
