package com.specu.food_truck_eater.dto;

import com.specu.food_truck_eater.model.StatutCommande;

import jakarta.validation.constraints.NotNull;

public record StatutRequest(@NotNull(message = "Le statut est requis") StatutCommande statut) {
}
