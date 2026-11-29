package com.textilclear.backend.Dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClimaLimaExternoDto {
    private String proveedor;
    private String distrito;
    private Double latitud;
    private Double longitud;
    private Double temperaturaCelsius;
    private Integer humedadPorcentaje;
    private Double precipitacionMm;
    private Double vientoKmh;
    private String condicion;
    private String recomendacionDespachoTextil;
    private String estadoConexion; // LIVE | FALLBACK
}
