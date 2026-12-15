package com.specu.food_truck_eater.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Pas de champ "role" : toute inscription publique crée un CLIENT
public record InscriptionRequest(
        @NotBlank(message = "Le nom d'utilisateur est requis")
        @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères") String username,
        @NotBlank(message = "Le mot de passe est requis")
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères") String motDePasse) {
}
