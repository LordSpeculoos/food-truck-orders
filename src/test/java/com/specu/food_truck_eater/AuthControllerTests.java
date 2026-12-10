package com.specu.food_truck_eater;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.security.JwtService;
import com.specu.food_truck_eater.service.UserService;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTests {

    @Autowired MockMvc mvc;
    @Autowired UserService userService;
    @Autowired JwtService jwtService;

    private String nomUnique() {
        return "user-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void login_renvoieUnJetonPourDesIdentifiantsCorrects() throws Exception {
        String nom = nomUnique();
        userService.registerUser(nom, "motdepasse123");
        String corps = "{\"username\":\"" + nom + "\",\"motDePasse\":\"motdepasse123\"}";

        mvc.perform(post("/api/auth/login").contentType("application/json").content(corps))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.role").value("CLIENT"));
    }

    @Test
    void login_refuseUnMauvaisMotDePasse() throws Exception {
        String nom = nomUnique();
        userService.registerUser(nom, "motdepasse123");
        String corps = "{\"username\":\"" + nom + "\",\"motDePasse\":\"mauvais-mot-de-passe\"}";

        mvc.perform(post("/api/auth/login").contentType("application/json").content(corps))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_bloquePendantUneMinuteApresCinqEchecs() throws Exception {
        String nom = nomUnique();
        userService.registerUser(nom, "motdepasse123");
        String mauvais = "{\"username\":\"" + nom + "\",\"motDePasse\":\"mauvais-mot-de-passe\"}";
        String bon = "{\"username\":\"" + nom + "\",\"motDePasse\":\"motdepasse123\"}";

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType("application/json").content(mauvais))
                    .andExpect(status().isUnauthorized());
        }

        // 6e essai : bloqué, même avec le bon mot de passe
        mvc.perform(post("/api/auth/login").contentType("application/json").content(bon))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void jeton_valideDonneAccesAuxRessourcesProtegees() throws Exception {
        String nom = nomUnique();
        userService.registerUser(nom, "motdepasse123");
        String jeton = jwtService.genererToken(nom, Role.CLIENT);

        mvc.perform(get("/api/users").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk());
    }

    @Test
    void jeton_falsifieEstRefuse() throws Exception {
        // On modifie un caractère au milieu de la signature (ajouter un caractère en fin ne suffit pas :
        // le dernier caractère Base64 ne porte que quelques bits)
        String valide = jwtService.genererToken("quelquun", Role.ADMIN);
        int debut = valide.lastIndexOf('.') + 1;
        int milieu = debut + (valide.length() - debut) / 2;
        char remplacant = valide.charAt(milieu) == 'A' ? 'B' : 'A';
        String jeton = valide.substring(0, milieu) + remplacant + valide.substring(milieu + 1);

        mvc.perform(get("/api/users").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jetonDeClientNeDonnePasAccesAuxRoutesAdmin() throws Exception {
        String nom = nomUnique();
        userService.registerUser(nom, "motdepasse123");
        String jeton = jwtService.genererToken(nom, Role.CLIENT);

        mvc.perform(get("/api/admin/cuisiniers").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isForbidden());
    }
}
