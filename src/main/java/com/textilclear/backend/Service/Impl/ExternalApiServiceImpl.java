package com.textilclear.backend.Service.Impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.textilclear.backend.Dto.ClimaLimaExternoDto;
import com.textilclear.backend.Dto.GeocodificacionExternaDto;
import com.textilclear.backend.Dto.RutaVialExternaDto;
import com.textilclear.backend.Dto.TipoCambioExternoDto;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Service.ExternalApiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Integracion 100% en vivo con APIs externas reales (cero coordenadas ni tasas hardcodeadas):
 * 1) Google Maps Geocoding & Directions API (si GOOGLE_MAPS_API_KEY esta configurado)
 *    + ArcGIS World Geocoder, OpenStreetMap Nominatim y OSRM Road Routing API en vivo.
 * 2) Open ExchangeRate API (https://open.er-api.com/v6/latest/PEN) para tipo de cambio PEN/USD/EUR.
 * 3) Open-Meteo Weather API (https://api.open-meteo.com/v1/forecast) para clima en tiempo real.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalApiServiceImpl implements ExternalApiService {

    private final RestTemplate restTemplate;

    @Value("${textilclear.maps.google-api-key:}")
    private String googleMapsApiKey;

    private TipoCambioExternoDto cachedFx;
    private Instant cachedFxTime = Instant.EPOCH;

    private final Map<String, GeocodificacionExternaDto> geocodeCache = new ConcurrentHashMap<>();
    private final Map<String, RutaVialExternaDto> routeCache = new ConcurrentHashMap<>();
    private final Map<String, ClimaLimaExternoDto> weatherCache = new ConcurrentHashMap<>();
    private Instant cachedWeatherTime = Instant.EPOCH;

    @Override
    public TipoCambioExternoDto obtenerTipoCambioPen() {
        if (cachedFx != null && Instant.now().isBefore(cachedFxTime.plusSeconds(600))) {
            return cachedFx;
        }
        try {
            URI uri = URI.create("https://open.er-api.com/v6/latest/PEN");
            JsonNode root = restTemplate.getForObject(uri, JsonNode.class);
            if (root != null && "success".equalsIgnoreCase(root.path("result").asText())) {
                JsonNode rates = root.path("rates");
                BigDecimal usd = toRate(rates.path("USD"));
                BigDecimal eur = toRate(rates.path("EUR"));
                BigDecimal brl = toRate(rates.path("BRL"));
                BigDecimal mxn = toRate(rates.path("MXN"));

                Map<String, BigDecimal> map = new LinkedHashMap<>();
                map.put("USD", usd);
                map.put("EUR", eur);
                map.put("BRL", brl);
                map.put("MXN", mxn);
                map.put("COP", toRate(rates.path("COP")));
                map.put("CLP", toRate(rates.path("CLP")));

                cachedFx = TipoCambioExternoDto.builder()
                        .proveedor("Open ExchangeRate API (open.er-api.com)")
                        .monedaBase("PEN")
                        .tasaUsd(usd)
                        .tasaEur(eur)
                        .tasaBrl(brl)
                        .tasaMxn(mxn)
                        .tasas(map)
                        .ultimaActualizacion(root.path("time_last_update_utc").asText(Instant.now().toString()))
                        .estadoConexion("LIVE")
                        .build();
                cachedFxTime = Instant.now();
                return cachedFx;
            }
            throw new BadRequestException("Respuesta invalida de Open ExchangeRate API");
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            if (cachedFx != null) {
                log.warn("Usando ultima tasa en cache por error temporal de red: {}", ex.getMessage());
                return cachedFx;
            }
            throw new BadRequestException("No se pudo obtener el tipo de cambio en vivo: " + ex.getMessage());
        }
    }

    @Override
    public GeocodificacionExternaDto geocodificarDireccionLima(String direccion) {
        String query = (direccion == null || direccion.isBlank()) ? "Gamarra, La Victoria, Lima, Peru" : direccion.trim();
        String cacheKey = query.toLowerCase(Locale.ROOT);
        if (geocodeCache.containsKey(cacheKey)) {
            return geocodeCache.get(cacheKey);
        }

        // 1) Proveedor primario: Google Maps Geocoding API (si hay API Key configurada)
        if (googleMapsApiKey != null && !googleMapsApiKey.isBlank()) {
            GeocodificacionExternaDto googleRes = intentarGoogleGeocoding(query);
            if (googleRes != null) {
                geocodeCache.put(cacheKey, googleRes);
                return googleRes;
            }
        }

        // 2) Proveedor real en vivo: ArcGIS World Geocoding API (precision por numero de puerta en Lima/Peru)
        String[] intentos = construirConsultasGeocoding(query);
        for (String fullQuery : intentos) {
            GeocodificacionExternaDto arcgisRes = intentarArcGis(query, fullQuery);
            if (arcgisRes != null) {
                geocodeCache.put(cacheKey, arcgisRes);
                return arcgisRes;
            }
        }

        // 3) Proveedor real en vivo secundario: OpenStreetMap Nominatim API
        for (String fullQuery : intentos) {
            GeocodificacionExternaDto nomRes = intentarNominatim(query, fullQuery);
            if (nomRes != null) {
                geocodeCache.put(cacheKey, nomRes);
                return nomRes;
            }
        }

        throw new BadRequestException("No se pudo geocodificar la direccion en las APIs de mapas en vivo: " + query);
    }

    @Override
    public RutaVialExternaDto calcularRutaVial(List<double[]> waypointsLatLon) {
        if (waypointsLatLon == null || waypointsLatLon.size() < 2) {
            throw new BadRequestException("Se requieren al menos 2 coordenadas (origen y destino) para calcular una ruta vial");
        }

        List<double[]> cleanPoints = new ArrayList<>();
        for (double[] pt : waypointsLatLon) {
            if (cleanPoints.isEmpty()) {
                cleanPoints.add(pt);
            } else {
                double[] prev = cleanPoints.get(cleanPoints.size() - 1);
                if (Math.abs(prev[0] - pt[0]) > 1e-5 || Math.abs(prev[1] - pt[1]) > 1e-5) {
                    cleanPoints.add(pt);
                }
            }
        }
        if (cleanPoints.size() < 2) {
            return RutaVialExternaDto.builder()
                    .proveedor("OSRM Road Routing API (routing.openstreetmap.de)")
                    .distanciaKm(0.0)
                    .duracionMinutos(0)
                    .geometriaLatLon(cleanPoints)
                    .estadoConexion("LIVE")
                    .build();
        }

        String cacheKey = cleanPoints.stream()
                .map(c -> String.format(Locale.US, "%.5f,%.5f", c[0], c[1]))
                .collect(Collectors.joining("|"));
        if (routeCache.containsKey(cacheKey)) {
            return routeCache.get(cacheKey);
        }

        // 1) Google Maps Directions API si hay API Key configurada
        if (googleMapsApiKey != null && !googleMapsApiKey.isBlank()) {
            RutaVialExternaDto googleRoute = intentarGoogleDirections(cleanPoints);
            if (googleRoute != null) {
                routeCache.put(cacheKey, googleRoute);
                return googleRoute;
            }
        }

        // 2) OSRM OpenStreetMap Routing API en vivo (geometria vial real calle por calle)
        RutaVialExternaDto osrmRoute = intentarOsrmRouting(cleanPoints);
        if (osrmRoute != null) {
            routeCache.put(cacheKey, osrmRoute);
            return osrmRoute;
        }

        throw new BadRequestException("No se pudo calcular la ruta vial real desde el servicio de mapas externo");
    }

    @Override
    public ClimaLimaExternoDto obtenerClimaLima(String distrito, Double lat, Double lon) {
        String distName = (distrito != null && !distrito.isBlank()) ? distrito.trim() : "La Victoria, Lima";
        double targetLat;
        double targetLon;

        if (lat != null && lon != null) {
            targetLat = lat;
            targetLon = lon;
        } else {
            GeocodificacionExternaDto geo = geocodificarDireccionLima(distName);
            targetLat = geo.getLatitud();
            targetLon = geo.getLongitud();
        }

        String key = String.format(Locale.US, "%.2f,%.2f", targetLat, targetLon);
        if (weatherCache.containsKey(key) && Instant.now().isBefore(cachedWeatherTime.plusSeconds(600))) {
            return weatherCache.get(key);
        }

        try {
            URI uri = UriComponentsBuilder.fromHttpUrl("https://api.open-meteo.com/v1/forecast")
                    .queryParam("latitude", targetLat)
                    .queryParam("longitude", targetLon)
                    .queryParam("current", "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m,weather_code")
                    .queryParam("timezone", "America/Lima")
                    .build()
                    .encode()
                    .toUri();

            JsonNode root = restTemplate.getForObject(uri, JsonNode.class);
            if (root != null && root.has("current")) {
                JsonNode cur = root.path("current");
                double temp = cur.path("temperature_2m").asDouble();
                int humidity = cur.path("relative_humidity_2m").asInt();
                double precip = cur.path("precipitation").asDouble();
                double wind = cur.path("wind_speed_10m").asDouble();
                int code = cur.path("weather_code").asInt();

                String condicion = describirCodigoWmo(code);
                String recomendacion = construirRecomendacionTextil(precip, humidity);

                ClimaLimaExternoDto dto = ClimaLimaExternoDto.builder()
                        .proveedor("Open-Meteo Live Weather API (api.open-meteo.com)")
                        .distrito(distName)
                        .latitud(targetLat)
                        .longitud(targetLon)
                        .temperaturaCelsius(temp)
                        .humedadPorcentaje(humidity)
                        .precipitacionMm(precip)
                        .vientoKmh(wind)
                        .condicion(condicion)
                        .recomendacionDespachoTextil(recomendacion)
                        .estadoConexion("LIVE")
                        .build();
                weatherCache.put(key, dto);
                cachedWeatherTime = Instant.now();
                return dto;
            }
            throw new BadRequestException("Open-Meteo no devolvio datos climaticos actuales");
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            if (weatherCache.containsKey(key)) {
                return weatherCache.get(key);
            }
            throw new BadRequestException("No se pudo consultar el clima en vivo para " + distName + ": " + ex.getMessage());
        }
    }

    @Override
    public double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(R * c * 100.0) / 100.0;
    }

    private GeocodificacionExternaDto intentarGoogleGeocoding(String query) {
        try {
            String fullAddr = query.toLowerCase(Locale.ROOT).contains("peru") ? query : query + ", Lima, Peru";
            URI uri = UriComponentsBuilder.fromHttpUrl("https://maps.googleapis.com/maps/api/geocode/json")
                    .queryParam("address", fullAddr)
                    .queryParam("region", "pe")
                    .queryParam("language", "es")
                    .queryParam("key", googleMapsApiKey)
                    .build()
                    .encode()
                    .toUri();

            JsonNode root = restTemplate.getForObject(uri, JsonNode.class);
            if (root != null && "OK".equalsIgnoreCase(root.path("status").asText())) {
                JsonNode first = root.path("results").get(0);
                JsonNode loc = first.path("geometry").path("location");
                return GeocodificacionExternaDto.builder()
                        .proveedor("Google Maps Geocoding API (maps.googleapis.com)")
                        .consulta(query)
                        .direccionNormalizada(first.path("formatted_address").asText(fullAddr))
                        .latitud(loc.path("lat").asDouble())
                        .longitud(loc.path("lng").asDouble())
                        .estadoConexion("LIVE")
                        .build();
            }
        } catch (Exception ex) {
            log.warn("Google Geocoding fallo para '{}': {}", query, ex.getMessage());
        }
        return null;
    }

    private GeocodificacionExternaDto intentarArcGis(String originalQuery, String fullQuery) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl("https://geocode.arcgis.com/arcgis/rest/services/World/GeocodeServer/findAddressCandidates")
                    .queryParam("SingleLine", fullQuery)
                    .queryParam("sourceCountry", "PER")
                    .queryParam("maxLocations", 1)
                    .queryParam("f", "json")
                    .build()
                    .encode()
                    .toUri();

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "TextilClear-B2B/2.0 (contacto@textilclear.pe)");
            ResponseEntity<JsonNode> resp = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class);
            JsonNode root = resp.getBody();
            JsonNode candidates = root != null ? root.path("candidates") : null;
            if (candidates != null && candidates.isArray() && !candidates.isEmpty()) {
                JsonNode first = candidates.get(0);
                JsonNode loc = first.path("location");
                double lat = loc.path("y").asDouble();
                double lon = loc.path("x").asDouble();
                if (lat != 0.0 && lon != 0.0) {
                    return GeocodificacionExternaDto.builder()
                            .proveedor("ArcGIS World Geocoding API (geocode.arcgis.com)")
                            .consulta(originalQuery)
                            .direccionNormalizada(first.path("address").asText(fullQuery))
                            .latitud(lat)
                            .longitud(lon)
                            .estadoConexion("LIVE")
                            .build();
                }
            }
        } catch (Exception ex) {
            log.warn("ArcGIS Geocoding fallo para '{}': {}", fullQuery, ex.getMessage());
        }
        return null;
    }

    private GeocodificacionExternaDto intentarNominatim(String originalQuery, String fullQuery) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl("https://nominatim.openstreetmap.org/search")
                    .queryParam("q", fullQuery)
                    .queryParam("format", "json")
                    .queryParam("countrycodes", "pe")
                    .queryParam("limit", 1)
                    .build()
                    .encode()
                    .toUri();

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "TextilClear-B2B/2.0 (contacto@textilclear.pe)");
            ResponseEntity<JsonNode> resp = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class);
            JsonNode arr = resp.getBody();
            if (arr != null && arr.isArray() && !arr.isEmpty()) {
                JsonNode first = arr.get(0);
                return GeocodificacionExternaDto.builder()
                        .proveedor("OpenStreetMap Nominatim API (nominatim.openstreetmap.org)")
                        .consulta(originalQuery)
                        .direccionNormalizada(first.path("display_name").asText(fullQuery))
                        .latitud(Double.parseDouble(first.path("lat").asText()))
                        .longitud(Double.parseDouble(first.path("lon").asText()))
                        .estadoConexion("LIVE")
                        .build();
            }
        } catch (Exception ex) {
            log.warn("Nominatim fallo para '{}': {}", fullQuery, ex.getMessage());
        }
        return null;
    }

    private RutaVialExternaDto intentarGoogleDirections(List<double[]> waypointsLatLon) {
        try {
            double[] start = waypointsLatLon.get(0);
            double[] end = waypointsLatLon.get(waypointsLatLon.size() - 1);
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl("https://maps.googleapis.com/maps/api/directions/json")
                    .queryParam("origin", String.format(Locale.US, "%f,%f", start[0], start[1]))
                    .queryParam("destination", String.format(Locale.US, "%f,%f", end[0], end[1]))
                    .queryParam("mode", "driving")
                    .queryParam("language", "es")
                    .queryParam("key", googleMapsApiKey);

            if (waypointsLatLon.size() > 2) {
                String mids = waypointsLatLon.subList(1, waypointsLatLon.size() - 1).stream()
                        .map(c -> String.format(Locale.US, "%f,%f", c[0], c[1]))
                        .collect(Collectors.joining("|"));
                builder.queryParam("waypoints", mids);
            }

            JsonNode root = restTemplate.getForObject(builder.build().encode().toUri(), JsonNode.class);
            if (root != null && "OK".equalsIgnoreCase(root.path("status").asText())) {
                JsonNode route = root.path("routes").get(0);
                double totalMeters = 0;
                double totalSeconds = 0;
                for (JsonNode leg : route.path("legs")) {
                    totalMeters += leg.path("distance").path("value").asDouble();
                    totalSeconds += leg.path("duration").path("value").asDouble();
                }
                String encoded = route.path("overview_polyline").path("points").asText("");
                List<double[]> geom = decodificarGooglePolyline(encoded);

                return RutaVialExternaDto.builder()
                        .proveedor("Google Maps Directions API")
                        .distanciaKm(Math.round((totalMeters / 1000.0) * 100.0) / 100.0)
                        .duracionMinutos(Math.max(1, (int) Math.ceil(totalSeconds / 60.0)))
                        .geometriaLatLon(geom)
                        .estadoConexion("LIVE")
                        .build();
            }
        } catch (Exception ex) {
            log.warn("Google Directions fallo: {}", ex.getMessage());
        }
        return null;
    }

    private RutaVialExternaDto intentarOsrmRouting(List<double[]> waypointsLatLon) {
        try {
            String coordsParam = waypointsLatLon.stream()
                    .map(c -> String.format(Locale.US, "%.6f,%.6f", c[1], c[0]))
                    .collect(Collectors.joining(";"));

            URI uri = URI.create("https://routing.openstreetmap.de/routed-car/route/v1/driving/"
                    + coordsParam + "?overview=full&geometries=geojson");

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "TextilClear-B2B/2.0 (contacto@textilclear.pe)");
            ResponseEntity<JsonNode> resp = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), JsonNode.class);
            JsonNode root = resp.getBody();
            if (root != null && "Ok".equalsIgnoreCase(root.path("code").asText())) {
                JsonNode route = root.path("routes").get(0);
                double meters = route.path("distance").asDouble();
                double seconds = route.path("duration").asDouble();
                JsonNode coordsNode = route.path("geometry").path("coordinates");

                List<double[]> geom = new ArrayList<>();
                if (coordsNode != null && coordsNode.isArray()) {
                    for (JsonNode pt : coordsNode) {
                        geom.add(new double[]{pt.get(1).asDouble(), pt.get(0).asDouble()});
                    }
                }

                return RutaVialExternaDto.builder()
                        .proveedor("OSRM Road Routing API (routing.openstreetmap.de)")
                        .distanciaKm(Math.round((meters / 1000.0) * 100.0) / 100.0)
                        .duracionMinutos(Math.max(1, (int) Math.ceil(seconds / 60.0)))
                        .geometriaLatLon(geom)
                        .estadoConexion("LIVE")
                        .build();
            }
        } catch (Exception ex) {
            log.warn("OSRM Road Routing fallo: {}", ex.getMessage());
        }
        return null;
    }

    private List<double[]> decodificarGooglePolyline(String encoded) {
        List<double[]> poly = new ArrayList<>();
        int index = 0;
        int len = encoded.length();
        int lat = 0;
        int lng = 0;
        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            poly.add(new double[]{lat / 1E5, lng / 1E5});
        }
        return poly;
    }

    private BigDecimal toRate(JsonNode node) {
        if (node == null || node.isMissingNode() || !node.isNumber()) {
            throw new BadRequestException("Tasa de cambio no disponible en la respuesta externa");
        }
        return BigDecimal.valueOf(node.asDouble()).setScale(4, RoundingMode.HALF_UP);
    }

    private String[] construirConsultasGeocoding(String query) {
        String lower = query.toLowerCase(Locale.ROOT);
        String base = lower.contains("lima")
                ? (lower.contains("peru") ? query : query + ", Peru")
                : query + ", Lima, Peru";
        String sinNumero = query.replaceAll("\\b\\d+\\b", "")
                .replaceAll("(?i)(jr\\.|av\\.|ca\\.|calle)", "")
                .replaceAll("\\s{2,}", " ")
                .trim();
        String simplified = sinNumero.isBlank() ? "La Victoria, Lima, Peru" : sinNumero + ", Lima, Peru";
        if (query.contains(",")) {
            String ultimo = query.substring(query.lastIndexOf(',') + 1).trim();
            return new String[]{base, simplified, ultimo + ", Lima, Peru"};
        }
        return new String[]{base, simplified};
    }

    private String describirCodigoWmo(int code) {
        if (code == 0) return "Despejado";
        if (code <= 3) return "Parcialmente nublado";
        if (code <= 48) return "Neblina costera";
        if (code <= 67) return "Llovizna / Lluvia ligera";
        return "Condicion climatica variable";
    }

    private String construirRecomendacionTextil(double precip, int humidity) {
        if (precip > 0.2) {
            return "Alerta de garua/lluvia: sellar fardos de algodon y rollos de tela con doble film impermeable antes del despacho.";
        }
        if (humidity >= 82) {
            return "Humedad costera alta (" + humidity + "%): utilizar bolsas hermeticas protectoras para prendas de Algodon Pima y French Terry.";
        }
        return "Condiciones optimas en Lima para despacho estandar de lotes y rollos textiles sin riesgo de humedad.";
    }
}
