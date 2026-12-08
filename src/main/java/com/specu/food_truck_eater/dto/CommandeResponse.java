package com.specu.food_truck_eater.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.specu.food_truck_eater.model.Commande;
import com.specu.food_truck_eater.model.LigneCommande;
import com.specu.food_truck_eater.model.StatutCommande;

// Représentation publique d'une commande : pas d'entité User complète (donc pas de mot de passe)
public record CommandeResponse(
        Long id,
        LocalDateTime heureDePassation,
        StatutCommande statut,
        String username,
        BigDecimal montantTotal,
        List<LigneResponse> lignes) {

    public record LigneResponse(Long platId, String nomPlat, int quantite, BigDecimal prixUnitaire) {
    }

    public static CommandeResponse depuis(Commande commande) {
        List<LigneResponse> lignes = commande.getLignes().stream()
                .map(CommandeResponse::depuisLigne)
                .toList();
        return new CommandeResponse(
                commande.getId(),
                commande.getHeureDePassation(),
                commande.getStatut(),
                commande.getUser().getUsername(),
                commande.getMontantTotal(),
                lignes);
    }

    private static LigneResponse depuisLigne(LigneCommande ligne) {
        return new LigneResponse(
                ligne.getPlat().getId(),
                ligne.getPlat().getNom(),
                ligne.getQuantite(),
                ligne.getPrixUnitaire());
    }
}
