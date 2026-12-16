package com.specu.food_truck_eater.config;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import com.specu.food_truck_eater.security.JwtAuthenticationFilter;
import com.specu.food_truck_eater.security.JwtService;

// Active les annotations @PreAuthorize sur les services
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Utilisé par AuthController pour vérifier les identifiants au login
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // Inscription et login publics ; le reste de l'API exige une authentification.
    // Deux moyens de s'authentifier : jeton JWT (Authorization: Bearer ...) ou HTTP Basic.
    // API sans session (STATELESS) et CSRF désactivé : les clients appellent en JSON.
    // CORS : seul le front de développement (Vite) peut appeler l'API depuis le navigateur (localhost + IP de CORS_IPS_AUTORISEES)
    @Bean
    public CorsConfigurationSource corsConfigurationSource(OriginesAutorisees origines) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origines.origines());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Retry-After")); // lisible par le front sur les réponses 429
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
                // Active le CORS de Spring Security : les requêtes preflight OPTIONS passent avant l'authentification
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/users/register", "/api/auth/login").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Handshake WebSocket public ; le JWT est vérifié à la trame CONNECT (StompAuthInterceptor)
                        .requestMatchers("/ws/**").permitAll()
                        // Documentation OpenAPI (springdoc) : Swagger UI et spécification JSON
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Console H2 (dev) : n'existe que si spring.h2.console.enabled=true ; ses identifiants sont ceux de la base
                        .requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated())
                // La console H2 s'affiche dans des frames de la même origine
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                // 401 / 403 de la chaîne de sécurité au même format JSON que le reste de l'API
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> ecrireErreur(res, 401, "NON_AUTHENTIFIE", "Authentification requise"))
                        .accessDeniedHandler((req, res, ex) -> ecrireErreur(res, 403, "ACCES_REFUSE", "Accès refusé")))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    private static void ecrireErreur(HttpServletResponse res, int statut, String code, String message) throws IOException {
        res.setStatus(statut);
        res.setContentType("application/json;charset=UTF-8");
        if (statut == 401) {
            res.setHeader("WWW-Authenticate", "Bearer");
        }
        // Valeurs constantes sans guillemets : JSON écrit à la main, identique au format ErreurReponse
        res.getWriter().write("{\"statut\":" + statut + ",\"code\":\"" + code + "\",\"message\":\"" + message + "\"}");
    }
}
