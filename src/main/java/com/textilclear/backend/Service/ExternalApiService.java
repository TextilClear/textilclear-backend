package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.ClimaLimaExternoDto;
import com.textilclear.backend.Dto.GeocodificacionExternaDto;
import com.textilclear.backend.Dto.RutaVialExternaDto;
import com.textilclear.backend.Dto.TipoCambioExternoDto;

import java.util.List;

public interface ExternalApiService {
    TipoCambioExternoDto obtenerTipoCambioPen();
    GeocodificacionExternaDto geocodificarDireccionLima(String direccion);
    RutaVialExternaDto calcularRutaVial(List<double[]> waypointsLatLon);
    ClimaLimaExternoDto obtenerClimaLima(String distrito, Double lat, Double lon);
    double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2);
}
