package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteResponseDto {
    private String id;
    private String idFabricante;
    private String razonSocialFabricante;
    private String distritoFabricante;
    private Boolean fabricanteVerificado;
    private Double calificacionPromedio;
    private Long totalResenas;
    private String titulo;
    private String tipoProducto;
    private String material;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal precioTotal;
    private BigDecimal precioSugeridoIa;
    private BigDecimal precioUnitarioUsd;
    private String estado;
    private LocalDateTime fechaCreacion;
    private List<String> imagenes;
    private OfertaRelampagoResponseDto ofertaActiva;
}
