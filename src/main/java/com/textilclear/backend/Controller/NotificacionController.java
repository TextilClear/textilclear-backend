package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.NotificacionDto;
import com.textilclear.backend.Dto.PreferenciaNotificacionDto;
import com.textilclear.backend.Service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "11. Notificaciones y Preferencias", description = "Alertas de ofertas relampago, envios y preferencias del usuario (US08)")
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping("/usuario/{idUsuario}")
    @Operation(summary = "Listar bandeja de notificaciones de un usuario")
    public ResponseEntity<List<NotificacionDto>> listarPorUsuario(@PathVariable String idUsuario) {
        return ResponseEntity.ok(notificacionService.listarPorUsuario(idUsuario));
    }

    @GetMapping("/usuario/{idUsuario}/paginado")
    @Operation(summary = "Listar bandeja de notificaciones paginada en PostgreSQL (LIMIT/OFFSET)")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<NotificacionDto>> listarPorUsuarioPaginado(
            @PathVariable String idUsuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ResponseEntity.ok(notificacionService.listarPorUsuarioPaginado(idUsuario, page, size));
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas")
    @Operation(summary = "Contar notificaciones pendientes de lectura")
    public ResponseEntity<Map<String, Long>> contarNoLeidas(@PathVariable String idUsuario) {
        return ResponseEntity.ok(Map.of("noLeidas", notificacionService.contarNoLeidas(idUsuario)));
    }

    @PatchMapping("/{id}/leer")
    @Operation(summary = "Marcar una notificacion como leida")
    public ResponseEntity<NotificacionDto> marcarLeida(@PathVariable Long id) {
        return ResponseEntity.ok(notificacionService.marcarLeida(id));
    }

    @PatchMapping("/usuario/{idUsuario}/leer-todas")
    @Operation(summary = "Marcar todas las notificaciones del usuario como leidas")
    public ResponseEntity<Map<String, String>> marcarTodasLeidas(@PathVariable String idUsuario) {
        notificacionService.marcarTodasLeidas(idUsuario);
        return ResponseEntity.ok(Map.of("mensaje", "Todas las notificaciones marcadas como leidas"));
    }

    @GetMapping("/preferencias/{idUsuario}")
    @Operation(summary = "US08: Consultar preferencias de alertas de ofertas relampago y envios")
    public ResponseEntity<PreferenciaNotificacionDto> obtenerPreferencias(@PathVariable String idUsuario) {
        return ResponseEntity.ok(notificacionService.obtenerPreferencias(idUsuario));
    }

    @PutMapping("/preferencias/{idUsuario}")
    @Operation(summary = "US08: Actualizar preferencias de alertas y materiales de interes")
    public ResponseEntity<PreferenciaNotificacionDto> actualizarPreferencias(
            @PathVariable String idUsuario,
            @RequestBody PreferenciaNotificacionDto dto) {
        return ResponseEntity.ok(notificacionService.actualizarPreferencias(idUsuario, dto));
    }
}
