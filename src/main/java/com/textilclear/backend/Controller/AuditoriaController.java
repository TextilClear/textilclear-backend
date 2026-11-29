package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.AuditoriaDto;
import com.textilclear.backend.Service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "10. Auditoria y Trazabilidad", description = "Historial inmutable de logs via AuditoriaRepository y Service")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    @Operation(summary = "Listar todas las operaciones de auditoria registradas via AuditoriaRepository")
    public ResponseEntity<List<AuditoriaDto>> listarTodos() {
        return ResponseEntity.ok(auditoriaService.listarTodos());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar auditoria paginada en PostgreSQL (LIMIT/OFFSET) con filtros opcionales")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<AuditoriaDto>> listarPaginado(
            @RequestParam(required = false) String tabla,
            @RequestParam(required = false) String operacion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(auditoriaService.listarPaginado(tabla, operacion, page, size));
    }

    @GetMapping("/tabla/{tabla}")
    @Operation(summary = "Consultar el historial de eventos por nombre de tabla")
    public ResponseEntity<List<AuditoriaDto>> listarPorTabla(@PathVariable String tabla) {
        return ResponseEntity.ok(auditoriaService.listarPorTabla(tabla));
    }

    @GetMapping("/operacion/{tipoOperacion}")
    @Operation(summary = "Filtrar eventos por tipo de operacion (INSERT, UPDATE, DELETE, LOGIN, EXPORT)")
    public ResponseEntity<List<AuditoriaDto>> listarPorOperacion(@PathVariable String tipoOperacion) {
        return ResponseEntity.ok(auditoriaService.listarPorOperacion(tipoOperacion));
    }

    @GetMapping("/usuario/{idUsuario}")
    @Operation(summary = "Consultar historial de acciones ejecutadas por un usuario")
    public ResponseEntity<List<AuditoriaDto>> listarPorUsuario(@PathVariable String idUsuario) {
        return ResponseEntity.ok(auditoriaService.listarPorUsuario(idUsuario));
    }

    @GetMapping("/registro/{tabla}/{idRegistro}")
    @Operation(summary = "Recuperar la trazabilidad completa de cambios sobre un registro especifico")
    public ResponseEntity<List<AuditoriaDto>> listarPorRegistro(@PathVariable String tabla, @PathVariable String idRegistro) {
        return ResponseEntity.ok(auditoriaService.listarPorRegistro(tabla, idRegistro));
    }
}
