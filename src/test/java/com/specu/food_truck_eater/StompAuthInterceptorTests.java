package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.security.JwtService;
import com.specu.food_truck_eater.security.StompAuthInterceptor;

// Test unitaire de l'intercepteur STOMP : les trames sont construites à la main, sans serveur.
class StompAuthInterceptorTests {

    private static final String TOPIC_CUISINE = "/topic/cuisine";

    private final JwtService jwtService = new JwtService("secret-de-test-au-moins-trente-deux-octets", 60);
    private final StompAuthInterceptor intercepteur = new StompAuthInterceptor(jwtService);

    // Attributs de session partagés entre CONNECT et SUBSCRIBE, comme dans une vraie connexion
    private Map<String, Object> sessionAttributes;

    @BeforeEach
    void nouvelleSession() {
        sessionAttributes = new HashMap<>();
    }

    private void connecter(String jeton) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setSessionAttributes(sessionAttributes);
        if (jeton != null) {
            accessor.setNativeHeader("Authorization", "Bearer " + jeton);
        }
        intercepteur.preSend(trame(accessor), null);
    }

    private void abonner(String destination) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setSessionAttributes(sessionAttributes);
        accessor.setDestination(destination);
        intercepteur.preSend(trame(accessor), null);
    }

    private Message<byte[]> trame(StompHeaderAccessor accessor) {
        accessor.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    @Test
    void connect_sansJeton_estRefuse() {
        assertThrows(AccessDeniedException.class, () -> connecter(null));
    }

    @Test
    void connect_avecJetonInvalide_estRefuse() {
        assertThrows(AccessDeniedException.class, () -> connecter("n-importe-quoi"));
    }

    @Test
    void cuisinier_peutSAbonnerALaCuisine() {
        connecter(jwtService.genererToken("chef", Role.COOK));

        assertDoesNotThrow(() -> abonner(TOPIC_CUISINE));
    }

    @Test
    void admin_peutSAbonnerALaCuisine() {
        connecter(jwtService.genererToken("admin", Role.ADMIN));

        assertDoesNotThrow(() -> abonner(TOPIC_CUISINE));
    }

    @Test
    void client_NePeutPasSAbonnerALaCuisine() {
        connecter(jwtService.genererToken("client", Role.CLIENT));

        assertThrows(AccessDeniedException.class, () -> abonner(TOPIC_CUISINE));
    }

    @Test
    void abonnementSansConnexion_EstRefuseSurLaCuisine() {
        assertThrows(AccessDeniedException.class, () -> abonner(TOPIC_CUISINE));
    }

    @Test
    void client_PeutSAbonnerAUnAutreTopic() {
        connecter(jwtService.genererToken("client", Role.CLIENT));

        assertDoesNotThrow(() -> abonner("/topic/autre"));
    }
}
