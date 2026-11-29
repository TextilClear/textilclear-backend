package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.ParadaEntregaDto;
import com.textilclear.backend.Dto.RutaDespachoDto;
import com.textilclear.backend.Dto.RutaOptimizadaDto;
import com.textilclear.backend.Dto.SeguimientoEnvioDto;
import com.textilclear.backend.Service.LogisticaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logistica")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "08. Logistica y Despacho en Lima", description = "Optimizacion y recalculo de rutas en Lima Metropolitana y seguimiento en vivo (US05, US11)")
public class LogisticaController {

    private final LogisticaService logisticaService;

    @PostMapping("/rutas")
    @Operation(summary = "US05: Crear una nueva hoja de ruta de despacho para un conductor")
    public ResponseEntity<RutaDespachoDto> crearRuta(@Valid @RequestBody RutaDespachoDto dto) {
        return new ResponseEntity<>(logisticaService.crearRuta(dto), HttpStatus.CREATED);
    }

    @GetMapping("/rutas")
    @Operation(summary = "Listar todas las rutas de despacho programadas")
    public ResponseEntity<List<RutaDespachoDto>> listarRutas() {
        return ResponseEntity.ok(logisticaService.listarRutas());
    }

    @GetMapping("/rutas/{id}")
    @Operation(summary = "Obtener el itinerario completo de una ruta con sus paradas de entrega")
    public ResponseEntity<RutaDespachoDto> obtenerRuta(@PathVariable Long id) {
        return ResponseEntity.ok(logisticaService.obtenerRuta(id));
    }

    @PostMapping("/rutas/{id}/paradas")
    @Operation(summary = "Agregar una parada de entrega a la ruta vinculada a una orden de compra")
    public ResponseEntity<ParadaEntregaDto> agregarParada(@PathVariable Long id, @Valid @RequestBody ParadaEntregaDto dto) {
        return new ResponseEntity<>(logisticaService.agregarParada(id, dto), HttpStatus.CREATED);
    }

    @PatchMapping("/paradas/{idParada}/estado")
    @Operation(summary = "Actualizar estado de entrega de una parada (PENDIENTE, ENTREGADO, REPROGRAMADO, FALLIDO)")
    public ResponseEntity<ParadaEntregaDto> actualizarEstadoParada(@PathVariable Long idParada, @RequestParam String nuevoEstado) {
        return ResponseEntity.ok(logisticaService.actualizarEstadoParada(idParada, nuevoEstado));
    }

    @PostMapping("/rutas/{id}/optimizar")
    @Operation(summary = "US05: Optimizar secuencia de paradas desde Gamarra usando geocodificacion OSM + distancia urbana Lima")
    public ResponseEntity<RutaOptimizadaDto> optimizarRuta(@PathVariable Long id) {
        return ResponseEntity.ok(logisticaService.optimizarRuta(id));
    }

    @PostMapping("/rutas/{id}/recalcular")
    @Operation(summary = "US05 Escenario 2: Omitir una parada no disponible y recalcular la ruta restante")
    public ResponseEntity<RutaOptimizadaDto> recalcularRuta(@PathVariable Long id, @RequestParam Long idParadaOmitida) {
        return ResponseEntity.ok(logisticaService.recalcularRutaOmitiendoParada(id, idParadaOmitida));
    }

    @GetMapping("/seguimiento/pedido/{idPedido}")
    @Operation(summary = "US11: Seguimiento en tiempo real del despacho con coordenadas, ETA, clima y alerta de proximidad < 500m")
    public ResponseEntity<SeguimientoEnvioDto> obtenerSeguimiento(@PathVariable String idPedido) {
        return ResponseEntity.ok(logisticaService.obtenerSeguimientoPorPedido(idPedido));
    }
}
