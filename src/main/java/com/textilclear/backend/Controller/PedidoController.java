package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.PedidoRequestDto;
import com.textilclear.backend.Dto.PedidoResponseDto;
import com.textilclear.backend.Service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "06. Gestion de Pedidos y Compras", description = "Creacion con custodia, cancelacion con reembolso, confirmacion y disputas (US03, US04)")
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @Operation(summary = "US03: Generar orden formal de compra reteniendo el pago en custodia protegida (Escrow)")
    public ResponseEntity<PedidoResponseDto> crearPedido(@Valid @RequestBody PedidoRequestDto dto) {
        return new ResponseEntity<>(pedidoService.crearPedido(dto), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar todas las ordenes de compra en el sistema")
    public ResponseEntity<List<PedidoResponseDto>> listarPedidos() {
        return ResponseEntity.ok(pedidoService.listarPedidos());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar pedidos paginados en PostgreSQL (LIMIT/OFFSET) por comprador, fabricante o global")
    public ResponseEntity<com.textilclear.backend.Dto.PageResponseDto<PedidoResponseDto>> listarPaginado(
            @RequestParam(required = false) String idComprador,
            @RequestParam(required = false) String idFabricante,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(pedidoService.listarPaginado(idComprador, idFabricante, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar estado detallado de un pedido por su ID")
    public ResponseEntity<PedidoResponseDto> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(id));
    }

    @GetMapping("/comprador/{idComprador}")
    @Operation(summary = "Listar las ordenes de compra efectuadas por un comprador")
    public ResponseEntity<List<PedidoResponseDto>> listarPorComprador(@PathVariable String idComprador) {
        return ResponseEntity.ok(pedidoService.listarPorComprador(idComprador));
    }

    @GetMapping("/fabricante/{idFabricante}")
    @Operation(summary = "US07: Listar las ventas recibidas correspondientes a los lotes de un taller")
    public ResponseEntity<List<PedidoResponseDto>> listarPorFabricante(@PathVariable String idFabricante) {
        return ResponseEntity.ok(pedidoService.listarPorFabricante(idFabricante));
    }

    @PostMapping("/{id}/confirmar-entrega")
    @Operation(summary = "US04: Confirmar recepcion conforme del lote para liberar automaticamente los fondos Escrow")
    public ResponseEntity<PedidoResponseDto> confirmarEntrega(@PathVariable String id) {
        return ResponseEntity.ok(pedidoService.confirmarEntrega(id));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "US03 Escenario 2: Cancelar pedido antes del despacho y reembolsar fondos al comprador")
    public ResponseEntity<PedidoResponseDto> cancelarPedido(@PathVariable String id) {
        return ResponseEntity.ok(pedidoService.cancelarPedido(id));
    }

    @PostMapping("/{id}/disputar")
    @Operation(summary = "US04 Escenario 2: Reportar problema con el pedido y congelar los fondos en custodia")
    public ResponseEntity<PedidoResponseDto> abrirDisputa(
            @PathVariable String id,
            @RequestParam(defaultValue = "Mercaderia defectuosa o no coincide con especificacion") String motivo) {
        return ResponseEntity.ok(pedidoService.abrirDisputa(id, motivo));
    }

    @PostMapping("/{id}/resolver-disputa")
    @Operation(summary = "Resolver una disputa en custodia (REEMBOLSAR al comprador o LIBERAR al fabricante)")
    public ResponseEntity<PedidoResponseDto> resolverDisputa(
            @PathVariable String id,
            @RequestParam String resolucion) {
        return ResponseEntity.ok(pedidoService.resolverDisputa(id, resolucion));
    }
}
