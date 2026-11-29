package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustodiaResponseDto {
    private String id;
    private String idPedido;
    private BigDecimal montoRetenido;
    private String estado;
    private String referenciaPasarela;
    private LocalDateTime fechaLiberacion;
}
