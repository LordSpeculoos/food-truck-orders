package com.specu.food_truck_eater.event;

import com.specu.food_truck_eater.dto.CommandeResponse;

// Publié par CommandeService après un changement de statut ; traité une fois la transaction validée
public record StatutCommandeChange(CommandeResponse commande) {
}
