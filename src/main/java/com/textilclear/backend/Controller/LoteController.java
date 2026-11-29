package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.LoteRequestDto;
import com.textilclear.backend.Dto.LoteResponseDto;
import com.textilclear.backend.Dto.PrecioIaRequestDto;
import com.textilclear.backend.Dto.PrecioIaResponseDto;
import com.textilclear.backend.Service.LoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/lotes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "04. Catalogo de Lotes de Sobrestock", description = "Publicacion, busqueda avanzada multi-filtro y precio sugerido con IA (US01, US02, US06, US07)")
public class LoteController {

    private final LoteService loteService;

    @PostMapping
    @Operation(summary = "US01: Publicar un nuevo lote de sobrestock textil con galeria de imagenes")
    public ResponseEntity<LoteResponseDto> publicarLote(@Valid @RequestBody LoteRequestDto dto) {
        return new ResponseEntity<>(loteService.publicarLote(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar datos de un lote de sobrestock activo")
    public ResponseEntity<LoteResponseDto> actualizarLote(@PathVariable String id, @Valid @RequestBody LoteRequestDto dto) {
        return ResponseEntity.ok(loteService.actualizarLote(id, dto));
    }

    @GetMapping
    @Operation(summary = "Listar todos los lotes del sistema")
    public ResponseEntity<List<LoteResponseDto>> listarTodos() {
        return ResponseEntity.ok(loteService.listarTodos());
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Listar solo los lotes DISPONIBLE para compra directa")
    public ResponseEntity<List<LoteResponseDto>> listarDisponibles() {
        return ResponseEntity.ok(loteService.listarDisponibles());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle completo de un lote por su ID")
    public ResponseEntity<LoteResponseDto> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(loteService.obtenerPorId(id));
    }

    @GetMapping("/filtrar")
    @Operation(summary = "US06: Filtro y busqueda avanzada por texto, tipo, material, distrito Lima, cantidad, precio y ofertas relampago")
    public ResponseEntity<List<LoteResponseDto>> filtrarLotes(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String tipoProducto,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String distrito,
            @RequestParam(required = false) Integer minCantidad,
            @RequestParam(required = false) BigDecimal minPrecio,
            @RequestParam(required = false) BigDecimal maxPrecio,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Boolean soloOfertas
    ) {
        return ResponseEntity.ok(loteService.filtrarLotes(
                search, tipoProducto, material, distrito, minCantidad, minPrecio, maxPrecio, estado, soloOfertas));
    }

    @GetMapping("/filtrar/paginado")
    @Operation(summary = "Filtrado avanzado de lotes paginado en PostgreSQL (LIMIT/OFFSET)")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<LoteResponseDto>> filtrarLotesPaginado(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String tipoProducto,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String distrito,
            @RequestParam(required = false) Integer minCantidad,
            @RequestParam(required = false) BigDecimal minPrecio,
            @RequestParam(required = false) BigDecimal maxPrecio,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Boolean soloOfertas,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size
    ) {
        return ResponseEntity.ok(loteService.filtrarLotesPaginado(
                search, tipoProducto, material, distrito, minCantidad, minPrecio, maxPrecio, estado, soloOfertas, page, size));
    }

    @GetMapping("/fabricante/{idFabricante}")
    @Operation(summary = "US07: Listar los lotes pertenecientes a un taller o fabricante especifico")
    public ResponseEntity<List<LoteResponseDto>> listarPorFabricante(@PathVariable String idFabricante) {
        return ResponseEntity.ok(loteService.listarPorFabricante(idFabricante));
    }

    @PostMapping("/calcular-precio-ia")
    @Operation(summary = "US02: Calcular precio de liquidacion sugerido por IA con equivalencia USD en vivo")
    public ResponseEntity<PrecioIaResponseDto> calcularPrecioIa(@Valid @RequestBody PrecioIaRequestDto dto) {
        return ResponseEntity.ok(loteService.calcularPrecioSugeridoIa(dto));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado comercial del lote (DISPONIBLE, RESERVADO, VENDIDO, PAUSADO)")
    public ResponseEntity<LoteResponseDto> cambiarEstado(@PathVariable String id, @RequestParam String nuevoEstado) {
        return ResponseEntity.ok(loteService.cambiarEstado(id, nuevoEstado));
    }
}
