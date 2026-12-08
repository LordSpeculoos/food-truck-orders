package com.specu.food_truck_eater.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.specu.food_truck_eater.model.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Création et lecture des jetons JWT (signature HMAC-SHA256)
@Service
public class JwtService {

    private static final int SECRET_MIN_OCTETS = 32;

    private final SecretKey cle;
    private final long dureeMinutes;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-minutes}") long dureeMinutes) {
        byte[] octets = secret.getBytes(StandardCharsets.UTF_8);
        if (octets.length < SECRET_MIN_OCTETS) {
            throw new IllegalStateException(
                    "JWT_SECRET doit faire au moins " + SECRET_MIN_OCTETS + " octets");
        }
        this.cle = Keys.hmacShaKeyFor(octets);
        this.dureeMinutes = dureeMinutes;
    }

    public String genererToken(String username, Role role) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim("role", role.name())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(dureeMinutes, ChronoUnit.MINUTES)))
                .signWith(cle)
                .compact();
    }

    // Lève une JwtException si le jeton est falsifié, expiré ou mal formé
    public Claims lireClaims(String token) {
        return Jwts.parser()
                .verifyWith(cle)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
