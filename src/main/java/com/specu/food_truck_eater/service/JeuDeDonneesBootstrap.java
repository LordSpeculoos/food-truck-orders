package com.specu.food_truck_eater.service;

import java.math.BigDecimal;
import java.security.SecureRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.repository.UserRepository;

// Jeu de données de développement : actif uniquement quand la base est H2 (URL jdbc:h2:...).
// La base H2 en mémoire étant recréée à chaque lancement, ces données sont réinsérées à chaque démarrage.
// Ne fait rien si les données existent déjà. Les identifiants ci-dessous sont réservés au développement.
@Component
@ConditionalOnExpression("'${spring.datasource.url:}'.startsWith('jdbc:h2:')")
public class JeuDeDonneesBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(JeuDeDonneesBootstrap.class);

    static final String CLIENT_USERNAME = "client_test";
    static final String CUISINIER_USERNAME = "cuisinier_test";
    static final String ADMIN_USERNAME = "admin";
    // Mot de passe commun à tous les comptes de démo : « motdepasse » suivi de 3 chiffres tirés au hasard à chaque démarrage
    static final String MOT_DE_PASSE_BASE = "motdepasse";
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    // Commun à tous les comptes de démo ; l'utilisateur de démo le lit dans la console au démarrage
    private String motDePasse;

    private final UserRepository userRepository;
    private final UserService userService;
    private final PlatRepository platRepository;

    public JeuDeDonneesBootstrap(UserRepository userRepository,
                                 UserService userService,
                                 PlatRepository platRepository) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.platRepository = platRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        motDePasse = MOT_DE_PASSE_BASE + String.format("%03d", ALEATOIRE.nextInt(1000));
        log.info("Comptes de démo (admin, cuisinier_test, client_test) : mot de passe « {} »", motDePasse);

        creerUtilisateurSiAbsent(CLIENT_USERNAME, Role.CLIENT);
        creerUtilisateurSiAbsent(CUISINIER_USERNAME, Role.COOK);
        creerUtilisateurSiAbsent(ADMIN_USERNAME, Role.ADMIN);

        if (platRepository.count() == 0) {
            platRepository.save(plat("Burger", "Boeuf, cheddar", "9.50", true));
            platRepository.save(plat("Pizza 4 fromages", "Bleu d'Auvergne, cheddar, St Nectaire, Mont d'Or", "19.15", true));
            platRepository.save(plat("Couca Coula", "Sucre", "2.00", false));
            log.info("Jeu de données H2 : 3 plats créés");
        }
    }

    private void creerUtilisateurSiAbsent(String username, Role role) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        userService.creerCompte(username, motDePasse, role);
        log.info("Jeu de données H2 : compte {} '{}' créé", role, username);
    }

    private Plat plat(String nom, String description, String prix, boolean disponible) {
        return Plat.builder()
                .nom(nom)
                .description(description)
                .prix(new BigDecimal(prix))
                .disponible(disponible)
                .build();
    }
}
