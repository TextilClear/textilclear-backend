package com.textilclear.backend.Dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RutaVialExternaDto {
    private String proveedor;
    private Double distanciaKm;
    private Integer duracionMinutos;
    private List<double[]> geometriaLatLon;
    private String estadoConexion;
}
