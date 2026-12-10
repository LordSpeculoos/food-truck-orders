package com.specu.food_truck_eater.security;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.specu.food_truck_eater.model.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Création et lecture des jetons JWT (signature HMAC-SHA256)
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final int SECRET_MIN_OCTETS = 32;

    private final SecretKey cle;
    private final long dureeMinutes;

    // Spring utilise ce constructeur. Sans JWT_SECRET :
    // - base H2 (démo, données effacées à chaque lancement) : clé aléatoire générée au démarrage,
    //   donc aucune clé publique dans le dépôt ; les jetons deviennent invalides au redémarrage ;
    // - autre base : erreur, la clé doit être fournie.
    @Autowired
    public JwtService(@Value("${jwt.secret:}") String secret,
                      @Value("${jwt.expiration-minutes}") long dureeMinutes,
                      @Value("${spring.datasource.url:}") String urlBase) {
        byte[] octets;
        if (secret == null || secret.isBlank()) {
            if (!urlBase.startsWith("jdbc:h2:")) {
                throw new IllegalStateException("JWT_SECRET est obligatoire hors H2");
            }
            octets = new byte[SECRET_MIN_OCTETS];
            new SecureRandom().nextBytes(octets);
            log.info("JWT_SECRET absent : clé aléatoire générée pour la base H2 (jetons invalides au redémarrage)");
        } else {
            octets = secret.getBytes(StandardCharsets.UTF_8);
        }
        if (octets.length < SECRET_MIN_OCTETS) {
            throw new IllegalStateException(
                    "JWT_SECRET doit faire au moins " + SECRET_MIN_OCTETS + " octets");
        }
        this.cle = Keys.hmacShaKeyFor(octets);
        this.dureeMinutes = dureeMinutes;
    }

    // Clé explicite (tests unitaires)
    public JwtService(String secret, long dureeMinutes) {
        this(secret, dureeMinutes, "");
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
