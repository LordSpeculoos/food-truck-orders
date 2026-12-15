package com.specu.food_truck_eater.service;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LigneCommandeRequest(
        @NotNull(message = "L'identifiant du plat est requis") Long platId,
        @Min(value = 1, message = "La quantité doit être supérieure à 0")
        @Max(value = 100, message = "La quantité ne peut pas dépasser 100") int quantite) {
}
