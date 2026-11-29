package com.textilclear.backend.Dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RutaOptimizadaDto {
    private Long idRuta;
    private String origenNombre;
    private Double origenLat;
    private Double origenLon;
    private Double distanciaTotalKm;
    private Integer tiempoEstimadoMinutos;
    private String algoritmoAplicado;
    private String proveedorRuta;
    private List<double[]> geometriaRuta;
    private ClimaLimaExternoDto climaLima;
    private List<ParadaGeolocalizada> paradasOrdenadas;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ParadaGeolocalizada {
        private Long idParada;
        private String idPedido;
        private Integer secuencia;
        private String estado;
        private String nombreComprador;
        private String direccionEnvio;
        private Double latitud;
        private Double longitud;
        private Double distanciaDesdeAnteriorKm;
        private Integer etaMinutosAcumulado;
    }
}
