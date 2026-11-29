package com.textilclear.backend.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret:TextilClearClaveSecretaSuperSegura2026UPCArquiWeb256BitsLongSecretKeyParaAutenticacionJwt!}")
    private String secretKeyString;

    @Value("${jwt.expiration:86400000}")
    private long expirationTime;

    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKeyString.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generarToken(String username, String rol) {
        return generarToken(username, rol, null);
    }

    public String generarToken(String username, String rol, String idUsuario) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTime);

        var builder = Jwts.builder()
                .subject(username)
                .claim("rol", rol)
                .issuedAt(now)
                .expiration(expiryDate);

        if (idUsuario != null) {
            builder.claim("idUsuario", idUsuario);
        }

        return builder.signWith(getSigningKey()).compact();
    }

    public boolean validarToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String obtenerUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public String obtenerRol(String token) {
        return parseClaims(token).get("rol", String.class);
    }

    public String obtenerIdUsuario(String token) {
        return parseClaims(token).get("idUsuario", String.class);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
