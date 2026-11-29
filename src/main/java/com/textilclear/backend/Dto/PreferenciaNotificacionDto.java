package com.textilclear.backend.Dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenciaNotificacionDto {
    private String idUsuario;
    private Boolean ofertasRelampagoActivas;
    private Boolean alertasEnvioActivas;
    private Boolean alertasCustodiaActivas;
    private String materialesInteres;
    private LocalDateTime fechaActualizacion;
}
