package com.specu.food_truck_eater.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.specu.food_truck_eater.repository.CommandeRepository;
import com.specu.food_truck_eater.repository.UserRepository;

// Utilisé dans les expressions @PreAuthorize via le nom de bean "securite"
@Component("securite")
public class SecuriteCommande {

    private final UserRepository userRepository;
    private final CommandeRepository commandeRepository;

    public SecuriteCommande(UserRepository userRepository, CommandeRepository commandeRepository) {
        this.userRepository = userRepository;
        this.commandeRepository = commandeRepository;
    }

    // L'utilisateur connecté (son username) est bien l'utilisateur d'id donné
    public boolean estSoiMeme(Authentication authentication, Long userId) {
        return userRepository.existsByIdAndUsername(userId, authentication.getName());
    }

    // La commande appartient à l'utilisateur connecté
    public boolean estProprietaireCommande(Authentication authentication, Long commandeId) {
        return commandeRepository.existsByIdAndUserUsername(commandeId, authentication.getName());
    }
}
