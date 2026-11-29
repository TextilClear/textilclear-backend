package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.CompradorDto;
import com.textilclear.backend.Service.CompradorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compradores")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "03. Gestion de Compradores", description = "Endpoints para consulta y actualizacion de datos de compradores y revendedores")
public class CompradorController {

    private final CompradorService compradorService;

    @GetMapping
    @Operation(summary = "Listar todos los compradores registrados")
    public ResponseEntity<List<CompradorDto>> listar() {
        return ResponseEntity.ok(compradorService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener perfil de comprador por ID de usuario")
    public ResponseEntity<CompradorDto> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(compradorService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar informacion de entrega y contacto del comprador")
    public ResponseEntity<CompradorDto> actualizar(@PathVariable String id, @Valid @RequestBody CompradorDto dto) {
        return ResponseEntity.ok(compradorService.actualizar(id, dto));
    }
}
