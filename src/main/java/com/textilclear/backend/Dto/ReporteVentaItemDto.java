package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteVentaItemDto {
    private String idPedido;
    private LocalDateTime fecha;
    private String tituloLote;
    private String material;
    private Integer cantidad;
    private String fabricante;
    private String comprador;
    private String estadoPedido;
    private String estadoCustodia;
    private BigDecimal montoTotal;
    private String referenciaPasarela;
}
