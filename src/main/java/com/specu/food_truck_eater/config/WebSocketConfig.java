package com.specu.food_truck_eater.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import com.specu.food_truck_eater.security.JwtService;
import com.specu.food_truck_eater.security.SecuriteCommande;
import com.specu.food_truck_eater.security.StompAuthInterceptor;

// WebSocket STOMP : la cuisine s'abonne à /topic/cuisine (changements de statut et nouvelles commandes),
// un client à /topic/commandes/{id} pour suivre sa commande.
// Le handshake (/ws) est public ; l'authentification se fait sur la trame CONNECT (voir StompAuthInterceptor).
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtService jwtService;
    private final SecuriteCommande securite;
    private final OriginesAutorisees origines;

    public WebSocketConfig(JwtService jwtService, SecuriteCommande securite, OriginesAutorisees origines) {
        this.jwtService = jwtService;
        this.securite = securite;
        this.origines = origines;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Mêmes origines que le CORS de l'API (localhost + IP de CORS_IPS_AUTORISEES)
        List<String> patterns = new ArrayList<>(List.of("http://localhost:*", "http://127.0.0.1:*"));
        patterns.addAll(origines.origines());
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns(patterns.toArray(String[]::new));
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new StompAuthInterceptor(jwtService, securite));
    }
}
