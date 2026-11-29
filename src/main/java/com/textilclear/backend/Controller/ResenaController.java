package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.ResenaDto;
import com.textilclear.backend.Dto.ResumenReputacionDto;
import com.textilclear.backend.Service.ResenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resenas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "09. Calificaciones y Reseñas", description = "Sistema de reputacion verificada 1-5 estrellas (US09)")
public class ResenaController {

    private final ResenaService resenaService;

    @PostMapping
    @Operation(summary = "US09: Calificar de 1 a 5 estrellas y comentar sobre un pedido entregado")
    public ResponseEntity<ResenaDto> crearResena(@Valid @RequestBody ResenaDto dto) {
        return new ResponseEntity<>(resenaService.crearResena(dto), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar todas las reseñas registradas en la plataforma")
    public ResponseEntity<List<ResenaDto>> listarTodas() {
        return ResponseEntity.ok(resenaService.listarTodas());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar reseñas paginadas en PostgreSQL (LIMIT/OFFSET)")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<ResenaDto>> listarTodasPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        return ResponseEntity.ok(resenaService.listarTodasPaginado(page, size));
    }

    @GetMapping("/fabricante/{idFabricante}")
    @Operation(summary = "Listar reseñas obtenidas por un fabricante especifico")
    public ResponseEntity<List<ResenaDto>> listarPorFabricante(@PathVariable String idFabricante) {
        return ResponseEntity.ok(resenaService.listarPorFabricante(idFabricante));
    }

    @GetMapping("/fabricante/{idFabricante}/resumen")
    @Operation(summary = "Obtener resumen estadistico de reputacion (promedio y distribucion de estrellas)")
    public ResponseEntity<ResumenReputacionDto> obtenerResumen(@PathVariable String idFabricante) {
        return ResponseEntity.ok(resenaService.obtenerResumenFabricante(idFabricante));
    }
}
