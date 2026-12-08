package com.specu.food_truck_eater.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.repository.UserRepository;

// Crée le premier ADMIN au démarrage, à partir des variables d'environnement ADMIN_USERNAME et ADMIN_PASSWORD.
// Sans ces variables, ou si le compte existe déjà, il ne fait rien (le mot de passe n'est jamais réinitialisé).
@Component
public class AdministrateurBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdministrateurBootstrap.class);

    private final UserRepository userRepository;
    private final UserService userService;
    private final String adminUsername;
    private final String adminPassword;

    public AdministrateurBootstrap(UserRepository userRepository,
                                   UserService userService,
                                   @Value("${ADMIN_USERNAME:}") String adminUsername,
                                   @Value("${ADMIN_PASSWORD:}") String adminPassword) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (adminUsername.isBlank() || adminPassword.isBlank()) {
            log.info("ADMIN_USERNAME / ADMIN_PASSWORD non définis : aucun compte administrateur créé au démarrage");
            return;
        }
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }
        userService.creerCompte(adminUsername, adminPassword, Role.ADMIN);
        log.info("Compte administrateur '{}' créé au démarrage", adminUsername);
    }
}
