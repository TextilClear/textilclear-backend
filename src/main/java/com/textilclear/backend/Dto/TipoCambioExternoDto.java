package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoCambioExternoDto {
    private String proveedor;
    private String monedaBase;
    private BigDecimal tasaUsd;
    private BigDecimal tasaEur;
    private BigDecimal tasaBrl;
    private BigDecimal tasaMxn;
    private Map<String, BigDecimal> tasas;
    private String ultimaActualizacion;
    private String estadoConexion; // LIVE | FALLBACK
}
