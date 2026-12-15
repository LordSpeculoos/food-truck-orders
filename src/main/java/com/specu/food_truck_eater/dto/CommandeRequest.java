package com.specu.food_truck_eater.dto;

import java.util.List;

import com.specu.food_truck_eater.service.LigneCommandeRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// userId : le client qui commande (un client ne peut commander que pour lui-même, vérifié dans le service)
public record CommandeRequest(
        @NotNull(message = "L'identifiant de l'utilisateur est requis") Long userId,
        @NotEmpty(message = "La commande doit contenir au moins un plat") List<@NotNull(message = "Ligne de commande invalide") @Valid LigneCommandeRequest> lignes) {
}
