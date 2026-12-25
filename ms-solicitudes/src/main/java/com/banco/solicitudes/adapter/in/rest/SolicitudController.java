package com.banco.solicitudes.adapter.in.rest;

import com.banco.solicitudes.adapter.in.rest.dto.SolicitudRequestDTO;
import com.banco.solicitudes.adapter.in.rest.dto.SolicitudResponseDTO;
import com.banco.solicitudes.adapter.in.rest.mapper.SolicitudMapper;
import com.banco.solicitudes.domain.model.Solicitud;
import com.banco.solicitudes.domain.port.in.AprobarSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.ConsultarSolicitudUseCase;
import com.banco.solicitudes.domain.port.in.CrearSolicitudUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST del microservicio de solicitudes.
 */
@RestController
@RequestMapping("/api/v1/solicitudes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Solicitudes", description = "API de solicitudes de apertura de productos financieros")
public class SolicitudController {

    private final CrearSolicitudUseCase crearSolicitudUseCase;
    private final AprobarSolicitudUseCase aprobarSolicitudUseCase;
    private final ConsultarSolicitudUseCase consultarSolicitudUseCase;
    private final SolicitudMapper mapper;

    @PostMapping
    @Operation(summary = "Crear una solicitud de apertura",
               description = "Valida el producto contra el microservicio de productos (REST). "
                       + "Si pasa las validaciones queda PENDIENTE; si no, queda RECHAZADA con el motivo.")
    @ApiResponse(responseCode = "201", description = "Solicitud creada (pendiente o rechazada con motivo)")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o solicitud duplicada")
    @ApiResponse(responseCode = "503", description = "Microservicio de productos no disponible")
    public ResponseEntity<SolicitudResponseDTO> crear(
            @Valid @RequestBody SolicitudRequestDTO request) {

        log.info("Creando solicitud para cliente {} y producto {}",
                request.getNumeroDocumento(), request.getCodigoProducto());

        Solicitud solicitud = mapper.toDomain(request);
        Solicitud creada = crearSolicitudUseCase.crear(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponseDTO(creada));
    }

    @PatchMapping("/{id}/aprobar")
    @Operation(summary = "Aprobar una solicitud pendiente",
               description = "Acción del asesor. Solo aplica a solicitudes en estado PENDIENTE.")
    @ApiResponse(responseCode = "200", description = "Solicitud aprobada")
    @ApiResponse(responseCode = "404", description = "Solicitud no encontrada")
    @ApiResponse(responseCode = "409", description = "La solicitud no está pendiente")
    public ResponseEntity<SolicitudResponseDTO> aprobar(
            @Parameter(description = "Identificador de la solicitud")
            @PathVariable Long id) {

        log.info("Aprobando solicitud {}", id);

        Solicitud aprobada = aprobarSolicitudUseCase.aprobar(id);
        return ResponseEntity.ok(mapper.toResponseDTO(aprobada));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una solicitud por su identificador")
    @ApiResponse(responseCode = "200", description = "Solicitud encontrada")
    @ApiResponse(responseCode = "404", description = "Solicitud no encontrada")
    public ResponseEntity<SolicitudResponseDTO> consultarPorId(
            @Parameter(description = "Identificador de la solicitud")
            @PathVariable Long id) {

        log.info("Consultando solicitud {}", id);

        Solicitud solicitud = consultarSolicitudUseCase.consultarPorId(id);
        return ResponseEntity.ok(mapper.toResponseDTO(solicitud));
    }

    @GetMapping("/cliente/{documento}")
    @Operation(summary = "Listar las solicitudes de un cliente")
    @ApiResponse(responseCode = "200", description = "Solicitudes del cliente")
    public ResponseEntity<List<SolicitudResponseDTO>> listarPorCliente(
            @Parameter(description = "Número de documento del cliente")
            @PathVariable String documento) {

        log.info("Listando solicitudes del cliente {}", documento);

        List<SolicitudResponseDTO> solicitudes = consultarSolicitudUseCase
                .listarPorCliente(documento)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();

        return ResponseEntity.ok(solicitudes);
    }
}
