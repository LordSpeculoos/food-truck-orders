package com.specu.food_truck_eater.notification;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.specu.food_truck_eater.event.StatutCommandeChange;

// Envoie le changement de statut (ou la nouvelle commande) à la cuisine et au canal de la commande, seulement après le commit :
// un client ne voit jamais un statut qui n'a pas été enregistré.
@Component
public class NotificationCuisine {

    private static final String DESTINATION = "/topic/cuisine";
    private static final String DESTINATION_COMMANDE = "/topic/commandes/";

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationCuisine(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatutChange(StatutCommandeChange evenement) {
        messagingTemplate.convertAndSend(DESTINATION, evenement.commande());
        // Canal propre à la commande : le client propriétaire y suit son statut
        messagingTemplate.convertAndSend(DESTINATION_COMMANDE + evenement.commande().id(), evenement.commande());
    }
}
