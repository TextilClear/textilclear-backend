package com.textilclear.backend.Dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {
    private String token;
    private String tipoToken;
    private String idUsuario;
    private String correo;
    private String rol;
    private String nombreVisible;
    private String distrito;
    private String estadoVerificacion;
    private String mensaje;
}
