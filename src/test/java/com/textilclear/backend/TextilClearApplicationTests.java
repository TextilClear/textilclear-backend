package com.textilclear.backend;

import com.textilclear.backend.Dto.PrecioIaRequestDto;
import com.textilclear.backend.Dto.PrecioIaResponseDto;
import com.textilclear.backend.Service.ExternalApiService;
import com.textilclear.backend.Service.LoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TextilClearApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoteService loteService;

    @Autowired
    private ExternalApiService externalApiService;

    @Test
    void contextLoadsAndSchemaValidatesAgainstPostgres() {
        assertThat(loteService.listarTodos()).isNotEmpty();
    }

    @Test
    void precioSugeridoIaCalculaDescuentoYEquivalenteUsd() {
        PrecioIaRequestDto req = PrecioIaRequestDto.builder()
                .tipoProducto("PRENDA_CONFECCIONADA")
                .material("Algodon Pima")
                .cantidad(200)
                .precioBase(new BigDecimal("25.00"))
                .build();
        PrecioIaResponseDto res = loteService.calcularPrecioSugeridoIa(req);
        assertThat(res.getPrecioSugeridoUnitario()).isLessThan(new BigDecimal("25.00"));
        assertThat(res.getPrecioSugeridoUsd()).isPositive();
        assertThat(res.getTipoCambioPenUsd()).isPositive();
    }

    @Test
    void catalogoPublicoYFiltradoAvanzadoRespondenOk() throws Exception {
        mockMvc.perform(get("/api/lotes/disponibles"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/lotes/filtrar")
                        .param("distrito", "La Victoria")
                        .param("estado", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].distritoFabricante").value("La Victoria"));

        mockMvc.perform(get("/api/lotes/filtrar"))
                .andExpect(status().isOk());
    }

    @Test
    void endpointsProtegidosRechazanSinJwt() throws Exception {
        mockMvc.perform(get("/api/reportes/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginYAccesoProtegidoConJwtFunciona() throws Exception {
        String body = "{\"correo\":\"admin@textilclear.pe\",\"contrasena\":\"admin123\"}";
        String json = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andReturn().getResponse().getContentAsString();

        String token = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(json).path("token").asText();

        mockMvc.perform(get("/api/reportes/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLotes").isNumber());

        mockMvc.perform(get("/api/auditoria")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void integracionesExternasDevuelvenDatosValidos() throws Exception {
        assertThat(externalApiService.obtenerTipoCambioPen().getTasaUsd()).isPositive();
        var geoHub = externalApiService.geocodificarDireccionLima("Jr. Gamarra 840, La Victoria");
        var geoDest = externalApiService.geocodificarDireccionLima("Av. Javier Prado Este 2465, San Borja");
        assertThat(geoHub.getEstadoConexion()).isEqualTo("LIVE");
        assertThat(geoDest.getEstadoConexion()).isEqualTo("LIVE");

        var rutaVial = externalApiService.calcularRutaVial(java.util.List.of(
                new double[]{geoHub.getLatitud(), geoHub.getLongitud()},
                new double[]{geoDest.getLatitud(), geoDest.getLongitud()}
        ));
        assertThat(rutaVial.getEstadoConexion()).isEqualTo("LIVE");
        assertThat(rutaVial.getGeometriaLatLon()).hasSizeGreaterThan(5);
        assertThat(rutaVial.getDistanciaKm()).isPositive();

        mockMvc.perform(get("/api/integraciones/tipo-cambio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monedaBase").value("PEN"));
        mockMvc.perform(get("/api/integraciones/clima-lima").param("distrito", "La Victoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperaturaCelsius").isNumber());
    }

    @Test
    void rbacYReglasDeVerificacionBloqueanAccesosIndebidos() throws Exception {
        // Fabricante NO debe poder ver auditoria ni aprobar talleres
        String fabLogin = "{\"correo\":\"confecciones.lima@textilclear.pe\",\"contrasena\":\"fabricante123\"}";
        String fabJson = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fabLogin))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String fabToken = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(fabJson).path("token").asText();

        mockMvc.perform(get("/api/auditoria").header("Authorization", "Bearer " + fabToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/fabricantes/22222222-2222-4222-8222-222222222201/estado-verificacion")
                        .param("nuevoEstado", "VERIFICADO")
                        .header("Authorization", "Bearer " + fabToken))
                .andExpect(status().isForbidden());

        // Admin NO debe poder aprobar nuevamente un taller que ya esta VERIFICADO
        String adminLogin = "{\"correo\":\"admin@textilclear.pe\",\"contrasena\":\"admin123\"}";
        String adminJson = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLogin))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String adminToken = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(adminJson).path("token").asText();

        mockMvc.perform(patch("/api/fabricantes/22222222-2222-4222-8222-222222222201/estado-verificacion")
                        .param("nuevoEstado", "VERIFICADO")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());

        // Verificar paginacion real del servidor en Auditoria y Catalogo (LIMIT/OFFSET)
        mockMvc.perform(get("/api/auditoria/paginado")
                        .param("page", "0")
                        .param("size", "2")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.totalElements").isNumber());

        mockMvc.perform(get("/api/lotes/filtrar/paginado")
                        .param("estado", "DISPONIBLE")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
    }
}
