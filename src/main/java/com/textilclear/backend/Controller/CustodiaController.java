package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.CustodiaResponseDto;
import com.textilclear.backend.Service.CustodiaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/custodia")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "07. Pagos y Custodia Segura (Escrow)", description = "Endpoints para monitoreo del dinero retenido en garantia hasta la conformidad de entrega")
public class CustodiaController {

    private final CustodiaService custodiaService;

    @GetMapping
    @Operation(summary = "Listar todas las transacciones de custodia registradas")
    public ResponseEntity<List<CustodiaResponseDto>> listarTodas() {
        return ResponseEntity.ok(custodiaService.listarTodas());
    }

    @GetMapping("/pedido/{idPedido}")
    @Operation(summary = "Consultar el estado de los fondos en custodia asociados a un pedido")
    public ResponseEntity<CustodiaResponseDto> obtenerPorPedido(@PathVariable String idPedido) {
        return ResponseEntity.ok(custodiaService.obtenerPorPedido(idPedido));
    }
}
