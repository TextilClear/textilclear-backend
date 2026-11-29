package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrecioIaResponseDto {
    private BigDecimal precioSugeridoUnitario;
    private BigDecimal rangoMinimo;
    private BigDecimal rangoMaximo;
    private Integer porcentajeDescuentoSugerido;
    private BigDecimal precioSugeridoUsd;
    private BigDecimal tipoCambioPenUsd;
    private String fuenteTipoCambio;
    private String mercadoReferencial;
    private String explicacion;
}
