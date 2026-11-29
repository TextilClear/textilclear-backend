package com.textilclear.backend.Controller;

import com.textilclear.backend.Dto.AuthResponseDto;
import com.textilclear.backend.Dto.LoginRequestDto;
import com.textilclear.backend.Dto.RegisterRequestDto;
import com.textilclear.backend.Service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "01. Autenticacion y Seguridad", description = "Registro, inicio de sesion JWT, perfil actual y BCrypt")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario (Fabricante, Comprador o Conductor)")
    public ResponseEntity<AuthResponseDto> registrar(@Valid @RequestBody RegisterRequestDto request) {
        return new ResponseEntity<>(authService.registrar(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener token JWT firmado")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil autenticado a partir del token JWT Bearer")
    public ResponseEntity<AuthResponseDto> perfilActual(Authentication authentication) {
        return ResponseEntity.ok(authService.obtenerPerfilActual(authentication.getName()));
    }
}
