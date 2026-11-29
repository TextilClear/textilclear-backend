package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.ReporteDashboardDto;
import com.textilclear.backend.Dto.ReporteVentaItemDto;
import com.textilclear.backend.Entity.UsuarioEntity;
import com.textilclear.backend.Repository.UsuarioRepository;
import com.textilclear.backend.Service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "12. Reportes y Analitica", description = "KPIs ejecutivos para toma de decisiones y exportacion PDF/CSV")
public class ReporteController {

    private final ReporteService reporteService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Obtener panel ejecutivo de KPIs, liquidez, distribucion por material/distrito y ranking de fabricantes")
    public ResponseEntity<ReporteDashboardDto> obtenerDashboard(
            @RequestParam(required = false) String idFabricante,
            Authentication auth) {
        return ResponseEntity.ok(reporteService.obtenerDashboard(resolverScopeFabricante(idFabricante, auth)));
    }

    @GetMapping("/ventas")
    @Operation(summary = "Consultar reporte detallado de ventas e inventario liquidado por rango de fechas")
    public ResponseEntity<List<ReporteVentaItemDto>> obtenerVentas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String idFabricante,
            Authentication auth) {
        return ResponseEntity.ok(reporteService.obtenerVentasPorRango(
                fechaInicio, fechaFin, resolverScopeFabricante(idFabricante, auth)));
    }

    @GetMapping("/ventas/paginado")
    @Operation(summary = "Consultar reporte detallado de ventas paginado en PostgreSQL (LIMIT/OFFSET)")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<ReporteVentaItemDto>> obtenerVentasPaginado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String idFabricante,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        return ResponseEntity.ok(reporteService.obtenerVentasPorRangoPaginado(
                fechaInicio, fechaFin, resolverScopeFabricante(idFabricante, auth), page, size));
    }

    @GetMapping("/export/csv")
    @Operation(summary = "Descargar reporte contable de ventas e inventario en formato Excel/CSV")
    public ResponseEntity<byte[]> exportarCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String idFabricante,
            Authentication auth) {
        byte[] csv = reporteService.exportarVentasCsv(
                fechaInicio, fechaFin, resolverScopeFabricante(idFabricante, auth));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=textilclear-reporte-ventas.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Descargar reporte ejecutivo de ventas e inventario en formato PDF")
    public ResponseEntity<byte[]> exportarPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String idFabricante,
            Authentication auth) {
        byte[] pdf = reporteService.exportarVentasPdf(
                fechaInicio, fechaFin, resolverScopeFabricante(idFabricante, auth));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=textilclear-reporte-ventas.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    /**
     * Si el usuario autenticado es FABRICANTE (no ADMIN), fuerza el filtro a su propio ID
     * para impedir que consulte o exporte ventas de otros talleres.
     */
    private String resolverScopeFabricante(String requestedId, Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return requestedId;
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (isAdmin) {
            return requestedId;
        }
        boolean isFabricante = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_FABRICANTE".equals(a.getAuthority()));
        if (isFabricante) {
            return usuarioRepository.findByCorreo(auth.getName())
                    .map(UsuarioEntity::getId)
                    .orElse(requestedId);
        }
        return requestedId;
    }
}
