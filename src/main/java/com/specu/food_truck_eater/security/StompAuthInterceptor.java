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
// - SUBSCRIBE sur /topic/commandes/{id} : COOK, ADMIN, ou le client propriétaire de la commande
public class StompAuthInterceptor implements ChannelInterceptor {

    static final String TOPIC_CUISINE = "/topic/cuisine";
    static final String PREFIXE_TOPIC_COMMANDE = "/topic/commandes/";
    private static final String PREFIXE = "Bearer ";
    private static final String CLE_AUTHENTIFICATION = "authentification";

    private final JwtService jwtService;
    private final SecuriteCommande securite;

    public StompAuthInterceptor(JwtService jwtService, SecuriteCommande securite) {
        this.jwtService = jwtService;
        this.securite = securite;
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
                Authentication authentification = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                accessor.setUser(authentification);
                // Conservé pour les trames suivantes de la même connexion (SUBSCRIBE)
                if (accessor.getSessionAttributes() != null) {
                    accessor.getSessionAttributes().put(CLE_AUTHENTIFICATION, authentification);
                }
            } catch (JwtException | IllegalArgumentException e) {
                throw new AccessDeniedException("Jeton invalide");
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
                && TOPIC_CUISINE.equals(accessor.getDestination())) {
            if (!estCuisine(authentificationDe(accessor))) {
                throw new AccessDeniedException("Abonnement réservé à la cuisine");
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
                && accessor.getDestination() != null
                && accessor.getDestination().startsWith(PREFIXE_TOPIC_COMMANDE)) {
            if (!peutSuivreCommande(authentificationDe(accessor), accessor.getDestination())) {
                throw new AccessDeniedException("Abonnement réservé à la cuisine ou au propriétaire de la commande");
            }
        }

        return message;
    }

    // Cuisine : toute commande ; client : seulement la sienne ; identifiant non numérique : refusé
    private boolean peutSuivreCommande(Authentication authentification, String destination) {
        if (authentification == null) {
            return false;
        }
        if (estCuisine(authentification)) {
            return true;
        }
        try {
            Long id = Long.valueOf(destination.substring(PREFIXE_TOPIC_COMMANDE.length()));
            return securite.estProprietaireCommande(authentification, id);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private Authentication authentificationDe(StompHeaderAccessor accessor) {
        if (accessor.getSessionAttributes() != null
                && accessor.getSessionAttributes().get(CLE_AUTHENTIFICATION) instanceof Authentication auth) {
            return auth;
        }
        return accessor.getUser() instanceof Authentication auth ? auth : null;
    }

    private boolean estCuisine(Authentication authentification) {
        return authentification != null && authentification.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COOK") || a.getAuthority().equals("ROLE_ADMIN"));
    }
}
