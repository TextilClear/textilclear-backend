package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfertaRelampagoResponseDto {
    private Long id;
    private String idLote;
    private String tituloLote;
    private BigDecimal precioOriginal;
    private BigDecimal porcentajeDescuento;
    private BigDecimal precioConDescuento;
    private LocalDateTime fechaExpiracion;
    private String estado;
    private boolean estaExpirada;
}
