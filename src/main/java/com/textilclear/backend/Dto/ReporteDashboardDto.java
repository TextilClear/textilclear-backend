package com.textilclear.backend.Dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteDashboardDto {
    private Long totalLotes;
    private Long lotesDisponibles;
    private Long lotesReservados;
    private Long lotesVendidos;
    private Long totalPedidos;
    private Long pedidosEntregados;
    private Long pedidosEnCustodia;
    private Long pedidosEnCamino;
    private Long pedidosDisputados;
    private Long ofertasRelampagoActivas;
    private BigDecimal ingresosLiberados;
    private BigDecimal fondosEnCustodia;
    private BigDecimal valorInventarioActivo;
    private Long unidadesLiquidadas;
    private Double calificacionPromedioGlobal;
    private BigDecimal tipoCambioPenUsd;
    private Map<String, Long> lotesPorMaterial;
    private Map<String, BigDecimal> ingresosPorDistrito;
    private Map<String, Long> pedidosPorEstado;
    private List<RankingFabricanteItem> rankingFabricantes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RankingFabricanteItem {
        private String idFabricante;
        private String razonSocial;
        private String distrito;
        private String estadoVerificacion;
        private Long lotesVendidos;
        private BigDecimal ingresosLiberados;
        private Double calificacionPromedio;
        private Long totalResenas;
    }
}
