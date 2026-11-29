package com.textilclear.backend.Dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacionDto {
    private Long id;
    private String idUsuario;
    private String titulo;
    private String mensaje;
    private String tipo;
    private String idReferencia;
    private Boolean leida;
    private LocalDateTime fechaCreacion;
}
