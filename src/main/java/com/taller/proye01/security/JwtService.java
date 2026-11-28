package com.taller.proye01.security;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMillis;
    private final String issuer;

    public JwtService(
            @Value("${jwt.secret.key}") String secretBase64,
            @Value("${jwt.time.expiration}") long expirationMillis,
            @Value("${jwt.issuer}") String issuer) {

        byte[] bytes = Decoders.BASE64.decode(secretBase64);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                "La clave JWT debe contener al menos 32 bytes"
            );
        }

        if (expirationMillis <= 0) {
            throw new IllegalArgumentException(
                "El tiempo de expiración JWT debe ser positivo"
            );
        }

        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMillis = expirationMillis;
        this.issuer = issuer;
    }

    public String generarToken(Integer usuarioId) {
        Instant ahora = Instant.now();

        return Jwts.builder()
                .issuer(issuer)
                .subject(usuarioId.toString())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(ahora))
                .expiration(
                    Date.from(ahora.plusMillis(expirationMillis))
                )
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Integer obtenerUsuarioId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getExpiration() == null) {
            throw new JwtException("El token no tiene vencimiento");
        }

        try {
            int id = Integer.parseInt(claims.getSubject());

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;
        } catch (NumberFormatException ex) {
            throw new JwtException("Identificador de usuario inválido");
        }
    }

    public long getExpirationSeconds() {
        return expirationMillis / 1000;
    }
}