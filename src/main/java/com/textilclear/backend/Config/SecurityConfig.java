package com.textilclear.backend.Config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.textilclear.backend.Security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            new ObjectMapper().writeValue(response.getOutputStream(), Map.of(
                                    "timestamp", LocalDateTime.now().toString(),
                                    "status", 401,
                                    "error", "No autorizado",
                                    "message", "Token JWT faltante, invalido o expirado"
                            ));
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            new ObjectMapper().writeValue(response.getOutputStream(), Map.of(
                                    "timestamp", LocalDateTime.now().toString(),
                                    "status", 403,
                                    "error", "Acceso denegado",
                                    "message", "No tienes permisos suficientes para esta operacion"
                            ));
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // OpenAPI / Swagger
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // Autenticacion publica
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        // Catalogo publico, ofertas, reseñas y contacto de Landing Page
                        .requestMatchers(HttpMethod.GET, "/api/lotes", "/api/lotes/disponibles", "/api/lotes/filtrar", "/api/lotes/filtrar/paginado", "/api/lotes/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ofertas-relampago/activas", "/api/ofertas-relampago/activas/paginado").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/resenas/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/fabricantes", "/api/fabricantes/paginado", "/api/fabricantes/{id}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/contacto").permitAll()
                        // Integraciones externas (tipo de cambio, geocodificacion y clima Lima)
                        .requestMatchers(HttpMethod.GET, "/api/integraciones/**").permitAll()
                        // Control de acceso estricto por rol (RBAC)
                        .requestMatchers("/api/auditoria/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/fabricantes/*/estado-verificacion").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/fabricantes/*/solicitar-verificacion").hasAnyRole("FABRICANTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/lotes", "/api/lotes/precio-sugerido-ia").hasAnyRole("FABRICANTE", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/lotes/*/estado").hasAnyRole("FABRICANTE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/lotes/*").hasAnyRole("FABRICANTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/ofertas-relampago").hasAnyRole("FABRICANTE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/ofertas-relampago/*").hasAnyRole("FABRICANTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/pedidos").hasAnyRole("COMPRADOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/pedidos/*/resolver-disputa").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/logistica/rutas", "/api/logistica/rutas/*/paradas",
                                "/api/logistica/rutas/*/optimizar", "/api/logistica/rutas/*/recalcular").hasAnyRole("CONDUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/logistica/paradas/*/estado").hasAnyRole("CONDUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reportes/ventas", "/api/reportes/ventas/paginado", "/api/reportes/export/**").hasAnyRole("FABRICANTE", "ADMIN")
                        // Todo lo demas requiere JWT valido
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Content-Disposition", "Authorization"));
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
