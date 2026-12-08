package com.specu.food_truck_eater.dto;

import com.specu.food_truck_eater.model.Role;

// Réponse du login : le jeton à envoyer ensuite dans "Authorization: Bearer <token>"
public record AuthResponse(String token, String type, String username, Role role) {
}
