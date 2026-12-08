package com.specu.food_truck_eater.security;

import java.util.List;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Claims;

// Contrôle les trames STOMP entrantes :
// - CONNECT : un JWT valide est obligatoire (en-tête natif "Authorization: Bearer ...")
// - SUBSCRIBE sur /topic/cuisine : réservé à COOK et ADMIN
public class StompAuthInterceptor implements ChannelInterceptor {

    static final String TOPIC_CUISINE = "/topic/cuisine";
    private static final String PREFIXE = "Bearer ";

    private final JwtService jwtService;

    public StompAuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String entete = accessor.getFirstNativeHeader("Authorization");
            if (entete == null || !entete.startsWith(PREFIXE)) {
                throw new AccessDeniedException("Jeton manquant");
            }
            try {
                Claims claims = jwtService.lireClaims(entete.substring(PREFIXE.length()).trim());
                String role = claims.get("role", String.class);
                accessor.setUser(new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
            } catch (JwtException | IllegalArgumentException e) {
                throw new AccessDeniedException("Jeton invalide");
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
                && TOPIC_CUISINE.equals(accessor.getDestination())) {
            boolean cuisine = accessor.getUser() instanceof Authentication authentification
                    && authentification.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_COOK") || a.getAuthority().equals("ROLE_ADMIN"));
            if (!cuisine) {
                throw new AccessDeniedException("Abonnement réservé à la cuisine");
            }
        }

        return message;
    }
}
