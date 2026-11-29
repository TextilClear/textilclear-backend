package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.ClimaLimaExternoDto;
import com.textilclear.backend.Dto.GeocodificacionExternaDto;
import com.textilclear.backend.Dto.TipoCambioExternoDto;
import com.textilclear.backend.Service.ExternalApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/integraciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "13. Integraciones API Externas", description = "Consumo en vivo de APIs externas: Tipo de cambio PEN/USD, Geocodificacion OSM Nominatim y Clima Open-Meteo Lima")
public class ExternalApiController {

    private final ExternalApiService externalApiService;

    @GetMapping("/tipo-cambio")
    @Operation(summary = "API Externa #1: Consultar tipo de cambio PEN -> USD/EUR/BRL/MXN en vivo (Open ExchangeRate API)")
    public ResponseEntity<TipoCambioExternoDto> obtenerTipoCambio() {
        return ResponseEntity.ok(externalApiService.obtenerTipoCambioPen());
    }

    @GetMapping("/geocodificar")
    @Operation(summary = "API Externa #2: Geocodificar direcciones de talleres o destinos en Lima (OpenStreetMap Nominatim API)")
    public ResponseEntity<GeocodificacionExternaDto> geocodificar(
            @RequestParam(defaultValue = "Jr. Gamarra 840, La Victoria") String direccion) {
        return ResponseEntity.ok(externalApiService.geocodificarDireccionLima(direccion));
    }

    @GetMapping("/clima-lima")
    @Operation(summary = "API Externa #3: Consultar clima y humedad en vivo en Lima para despacho textil (Open-Meteo API)")
    public ResponseEntity<ClimaLimaExternoDto> obtenerClimaLima(
            @RequestParam(defaultValue = "La Victoria") String distrito,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon) {
        return ResponseEntity.ok(externalApiService.obtenerClimaLima(distrito, lat, lon));
    }
}
