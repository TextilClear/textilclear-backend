package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.OfertaRelampagoRequestDto;
import com.textilclear.backend.Dto.OfertaRelampagoResponseDto;
import com.textilclear.backend.Service.OfertaRelampagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ofertas-relampago")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "05. Ofertas Relampago", description = "Endpoints para promociones de liquidacion de inventario con duracion de hasta 72 horas")
public class OfertaRelampagoController {

    private final OfertaRelampagoService ofertaService;

    @PostMapping
    @Operation(summary = "US08: Activar oferta relampago con descuento temporal para un lote")
    public ResponseEntity<OfertaRelampagoResponseDto> activarOferta(@Valid @RequestBody OfertaRelampagoRequestDto dto) {
        OfertaRelampagoResponseDto response = ofertaService.activarOferta(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/activas")
    @Operation(summary = "Listar todas las ofertas relampago vigentes y no expiradas")
    public ResponseEntity<List<OfertaRelampagoResponseDto>> listarActivas() {
        return ResponseEntity.ok(ofertaService.listarOfertasActivas());
    }

    @GetMapping("/activas/paginado")
    @Operation(summary = "Listar ofertas relampago activas paginadas en PostgreSQL (LIMIT/OFFSET)")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<OfertaRelampagoResponseDto>> listarActivasPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        return ResponseEntity.ok(ofertaService.listarOfertasActivasPaginado(page, size));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar manualmente una oferta relampago activa")
    public ResponseEntity<OfertaRelampagoResponseDto> cancelarOferta(@PathVariable Long id) {
        return ResponseEntity.ok(ofertaService.cancelarOferta(id));
    }
}
