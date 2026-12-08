package com.specu.food_truck_eater.dto;

// Pas de champ "role" : toute inscription publique crée un CLIENT
public record InscriptionRequest(String username, String motDePasse) {
}
