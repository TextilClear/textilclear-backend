package com.textilclear.backend.Dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaDto {
    private Long id;
    private String idUsuario;
    private String correoUsuario;
    private String nombreTabla;
    private String idRegistroAfectado;
    private String tipoOperacion;
    private String datosAnteriores;
    private String datosNuevos;
    private String direccionIp;
    private String estado;
    private LocalDateTime fechaHora;
}
