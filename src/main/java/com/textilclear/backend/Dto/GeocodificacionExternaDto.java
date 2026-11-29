package com.textilclear.backend.Dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeocodificacionExternaDto {
    private String proveedor;
    private String consulta;
    private String direccionNormalizada;
    private Double latitud;
    private Double longitud;
    private String estadoConexion; // LIVE | FALLBACK
}
