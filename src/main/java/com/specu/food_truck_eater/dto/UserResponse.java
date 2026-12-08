package com.specu.food_truck_eater.dto;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.User;

// Représentation publique d'un utilisateur : le mot de passe n'en fait jamais partie
public record UserResponse(Long id, String username, Role role) {

    public static UserResponse depuis(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }
}
