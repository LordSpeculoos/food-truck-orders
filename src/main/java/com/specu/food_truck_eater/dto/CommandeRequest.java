package com.specu.food_truck_eater.dto;

import java.util.List;

import com.specu.food_truck_eater.service.LigneCommandeRequest;

// userId : le client qui commande (un client ne peut commander que pour lui-même, vérifié dans le service)
public record CommandeRequest(Long userId, List<LigneCommandeRequest> lignes) {
}
