package com.specu.food_truck_eater.notification;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.specu.food_truck_eater.event.StatutCommandeChange;

// Envoie le changement de statut à la cuisine, seulement après le commit :
// un client ne voit jamais un statut qui n'a pas été enregistré.
@Component
public class NotificationCuisine {

    private static final String DESTINATION = "/topic/cuisine";

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationCuisine(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatutChange(StatutCommandeChange evenement) {
        messagingTemplate.convertAndSend(DESTINATION, evenement.commande());
    }
}
