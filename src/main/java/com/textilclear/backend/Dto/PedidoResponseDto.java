package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoResponseDto {
    private String id;
    private String idComprador;
    private String nombreComprador;
    private String idFabricante;
    private String idLote;
    private String tituloLote;
    private String materialLote;
    private Integer cantidadLote;
    private String razonSocialFabricante;
    private String distritoFabricante;
    private String direccionEnvio;
    private BigDecimal costoEnvio;
    private BigDecimal montoTotal;
    private String estado;
    private LocalDateTime fechaCreacion;
    private String estadoCustodia;
    private String referenciaPasarela;
    private Boolean tieneResena;
}
