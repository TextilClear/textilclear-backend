package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.FabricanteDto;
import com.textilclear.backend.Dto.VerificacionRucDto;
import com.textilclear.backend.Service.FabricanteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fabricantes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "02. Gestion de Fabricantes", description = "Endpoints para consulta, actualizacion y verificacion de RUC de talleres textiles")
public class FabricanteController {

    private final FabricanteService fabricanteService;

    @GetMapping
    @Operation(summary = "Listar todos los fabricantes textiles registrados")
    public ResponseEntity<List<FabricanteDto>> listar() {
        return ResponseEntity.ok(fabricanteService.listar());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar fabricantes textiles paginados en PostgreSQL (LIMIT/OFFSET)")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<FabricanteDto>> listarPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(fabricanteService.listarPaginado(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener perfil de fabricante por ID de usuario")
    public ResponseEntity<FabricanteDto> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(fabricanteService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar informacion comercial del fabricante")
    public ResponseEntity<FabricanteDto> actualizar(@PathVariable String id, @Valid @RequestBody FabricanteDto dto) {
        return ResponseEntity.ok(fabricanteService.actualizar(id, dto));
    }

    @PostMapping("/{id}/solicitar-verificacion")
    @Operation(summary = "US10: Enviar documento o ficha RUC para validacion tributaria")
    public ResponseEntity<FabricanteDto> solicitarVerificacion(@PathVariable String id, @Valid @RequestBody VerificacionRucDto dto) {
        return ResponseEntity.ok(fabricanteService.solicitarVerificacion(id, dto));
    }

    @PatchMapping("/{id}/estado-verificacion")
    @Operation(summary = "Actualizar estado de verificacion (VERIFICADO / RECHAZADO)")
    public ResponseEntity<FabricanteDto> cambiarEstadoVerificacion(@PathVariable String id, @RequestParam String nuevoEstado) {
        return ResponseEntity.ok(fabricanteService.cambiarEstadoVerificacion(id, nuevoEstado));
    }
}
