package com.specu.food_truck_eater;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationEventPublisher;
import java.nio.charset.StandardCharsets;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.converter.AbstractMessageConverter;
import org.springframework.util.MimeTypeUtils;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import com.specu.food_truck_eater.dto.CommandeResponse;
import com.specu.food_truck_eater.event.StatutCommandeChange;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.StatutCommande;
import com.specu.food_truck_eater.security.JwtService;

// Vrai serveur (port aléatoire) + vrai client STOMP. Aucune donnée n'est écrite en base :
// les jetons sont générés localement et l'événement est publié sans modification de données.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CuisineWebSocketTests {

    @LocalServerPort int port;
    @Autowired JwtService jwtService;
    @Autowired ApplicationEventPublisher eventPublisher;
    @Autowired PlatformTransactionManager transactionManager;

    private String url() {
        return "ws://localhost:" + port + "/ws";
    }

    private WebSocketStompClient client() {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        // Le serveur envoie du JSON (content-type application/json) : on lit le corps comme texte, quel que soit le type
        client.setMessageConverter(new AbstractMessageConverter(MimeTypeUtils.ALL) {
            @Override
            protected boolean supports(Class<?> clazz) {
                return String.class.equals(clazz);
            }

            @Override
            protected Object convertFromInternal(Message<?> message, Class<?> targetClass, Object hint) {
                return new String((byte[]) message.getPayload(), StandardCharsets.UTF_8);
            }

            @Override
            protected Object convertToInternal(Object payload, MessageHeaders headers, Object hint) {
                return payload;
            }
        });
        return client;
    }

    private StompHeaders entetesConnexion(String jeton) {
        StompHeaders headers = new StompHeaders();
        if (jeton != null) {
            headers.add("Authorization", "Bearer " + jeton);
        }
        return headers;
    }

    private StompSession connecter(WebSocketStompClient client, String jeton) throws Exception {
        return client.connectAsync(url(), new WebSocketHttpHeaders(), entetesConnexion(jeton),
                new StompSessionHandlerAdapter() {}).get(5, TimeUnit.SECONDS);
    }

    private void abonner(StompSession session, BlockingQueue<String> recus) {
        session.subscribe("/topic/cuisine", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return String.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                recus.add((String) payload);
            }
        });
    }

    // Simule le changement de statut : l'événement est publié dans une transaction validée
    private void publierChangementStatut() {
        CommandeResponse reponse = new CommandeResponse(42L, LocalDateTime.now(),
                StatutCommande.EN_PREPARATION, "client-test", BigDecimal.TEN, List.of());
        new TransactionTemplate(transactionManager).executeWithoutResult(
                statut -> eventPublisher.publishEvent(new StatutCommandeChange(reponse)));
    }

    @Test
    void connexionSansJetonEstRefusee() {
        assertThrows(Exception.class, () -> connecter(client(), null));
    }

    @Test
    void cuisinierRecoitLesChangementsDeStatut() throws Exception {
        BlockingQueue<String> recus = new LinkedBlockingQueue<>();
        StompSession session = connecter(client(), jwtService.genererToken("chef-test", Role.COOK));
        abonner(session, recus);
        Thread.sleep(500); // laisse le serveur enregistrer l'abonnement

        publierChangementStatut();

        String message = recus.poll(5, TimeUnit.SECONDS);
        assertThat(message).contains("EN_PREPARATION");
        session.disconnect();
    }

    @Test
    void clientNEstPasAbonnableALaCuisine() throws Exception {
        BlockingQueue<String> recus = new LinkedBlockingQueue<>();
        StompSession session = connecter(client(), jwtService.genererToken("client-test", Role.CLIENT));
        abonner(session, recus);
        Thread.sleep(500);

        publierChangementStatut();

        // Le serveur ferme la connexion après le refus : aucun message ne doit arriver
        assertThat(recus.poll(2, TimeUnit.SECONDS)).isNull();
    }
}
