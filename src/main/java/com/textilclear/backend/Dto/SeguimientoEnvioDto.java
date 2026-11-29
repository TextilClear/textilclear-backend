package com.textilclear.backend.Dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeguimientoEnvioDto {
    private String idPedido;
    private String estadoPedido;
    private String estadoParada;
    private Long idRuta;
    private String correoConductor;
    private Integer secuenciaParada;
    private String origenTaller;
    private Double origenLat;
    private Double origenLon;
    private String destinoEntrega;
    private Double destinoLat;
    private Double destinoLon;
    private Double vehiculoLat;
    private Double vehiculoLon;
    private Double distanciaRestanteKm;
    private Integer etaMinutos;
    private Boolean alertaProximidad500m;
    private String mensajeSeguimiento;
    private String proveedorRuta;
    private List<double[]> geometriaRuta;
    private ClimaLimaExternoDto climaDestino;
}
