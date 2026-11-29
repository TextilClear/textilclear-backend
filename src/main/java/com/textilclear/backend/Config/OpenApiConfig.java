package com.textilclear.backend.Config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("TextilClear RESTful API - Trabajo Final")
                        .version("2.0.0")
                        .description("Documentacion oficial OpenAPI 3.0 de los servicios RESTful de TextilClear.\n\n" +
                                "Curso: 1ASI0705 Arquitectura de Aplicaciones Web - Grupo 04 (UPC).\n" +
                                "Incluye seguridad stateless JWT, auditoria via Repository, reportes PDF/CSV para toma de decisiones e integracion de 3 APIs externas en vivo (Open ExchangeRate, OpenStreetMap Nominatim y Open-Meteo).")
                        .contact(new Contact()
                                .name("TextilClear - Grupo 04")
                                .url("https://github.com/TextilClear"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .tags(List.of(
                        new io.swagger.v3.oas.models.tags.Tag().name("01. Autenticacion y Seguridad").description("Registro, inicio de sesion JWT, perfil actual y BCrypt"),
                        new io.swagger.v3.oas.models.tags.Tag().name("02. Gestion de Fabricantes").description("Consulta, actualizacion y verificacion de RUC de talleres textiles (US10)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("03. Gestion de Compradores").description("Consulta y actualizacion de perfil de compradores y revendedores"),
                        new io.swagger.v3.oas.models.tags.Tag().name("04. Catalogo de Lotes de Sobrestock").description("Publicacion, busqueda avanzada multi-filtro y precio sugerido con IA (US01, US02, US06, US07)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("05. Ofertas Relampago").description("Liquidaciones temporales de hasta 72 horas con notificaciones automaticas (US08)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("06. Gestion de Pedidos y Compras").description("Creacion con custodia, cancelacion con reembolso, confirmacion y disputas (US03, US04)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("07. Pagos y Custodia Segura (Escrow)").description("Monitoreo y trazabilidad de fondos retenidos en garantia"),
                        new io.swagger.v3.oas.models.tags.Tag().name("08. Logistica y Despacho en Lima").description("Optimizacion y recalculo de rutas en Lima Metropolitana y seguimiento en vivo (US05, US11)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("09. Calificaciones y Reseñas").description("Sistema de reputacion verificada 1-5 estrellas (US09)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("10. Auditoria y Trazabilidad").description("Historial inmutable de logs via AuditoriaRepository y Service"),
                        new io.swagger.v3.oas.models.tags.Tag().name("11. Notificaciones y Preferencias").description("Alertas de ofertas relampago, envios y preferencias del usuario (US08)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("12. Reportes y Analitica").description("KPIs ejecutivos para toma de decisiones y exportacion PDF/CSV (US12)"),
                        new io.swagger.v3.oas.models.tags.Tag().name("13. Integraciones API Externas").description("Consumo en vivo de APIs externas: Tipo de cambio PEN/USD, Geocodificacion OSM Nominatim y Clima Open-Meteo Lima"),
                        new io.swagger.v3.oas.models.tags.Tag().name("14. Contacto Landing Page").description("Recepcion y gestion de mensajes desde la Landing Page")
                ))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
