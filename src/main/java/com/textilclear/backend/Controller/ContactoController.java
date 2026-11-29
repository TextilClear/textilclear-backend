package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.MensajeContactoDto;
import com.textilclear.backend.Service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "14. Contacto Landing Page", description = "Recepcion y gestion de mensajes enviados desde la Landing Page")
public class ContactoController {

    private final ContactoService contactoService;

    @PostMapping
    @Operation(summary = "Enviar mensaje de contacto desde la Landing Page")
    public ResponseEntity<MensajeContactoDto> registrar(@Valid @RequestBody MensajeContactoDto dto) {
        return new ResponseEntity<>(contactoService.registrarMensaje(dto), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar mensajes de contacto recibidos (requiere JWT)")
    public ResponseEntity<List<MensajeContactoDto>> listar() {
        return ResponseEntity.ok(contactoService.listarMensajes());
    }

    @PatchMapping("/{id}/atender")
    @Operation(summary = "Marcar mensaje de contacto como ATENDIDO")
    public ResponseEntity<MensajeContactoDto> marcarAtendido(@PathVariable Long id) {
        return ResponseEntity.ok(contactoService.marcarAtendido(id));
    }
}
