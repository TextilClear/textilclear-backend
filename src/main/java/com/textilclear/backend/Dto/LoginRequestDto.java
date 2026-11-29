package com.textilclear.backend.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequestDto {

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El formato del correo es invalido")
    @io.swagger.v3.oas.annotations.media.Schema(description = "Correo registrado del usuario", example = "admin@textilclear.pe")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @io.swagger.v3.oas.annotations.media.Schema(description = "Contraseña de acceso", example = "admin123")
    private String contrasena;
}
