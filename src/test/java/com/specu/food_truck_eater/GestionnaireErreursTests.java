package com.specu.food_truck_eater;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

// Tous les cas d'erreur doivent répondre au format ErreurReponse : {statut, code, message[, details]}
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GestionnaireErreursTests {

    @Autowired MockMvc mvc;
    @Autowired UserService userService;
    @Autowired JwtService jwtService;

    private String jetonPour(Role role) {
        String nom = "user-" + UUID.randomUUID().toString().substring(0, 8);
        userService.creerCompte(nom, "motdepasse123", role);
        return "Bearer " + jwtService.genererToken(nom, role);
    }

    @Test
    void jsonMalforme_renvoie400() throws Exception {
        mvc.perform(post("/api/plats").header("Authorization", jetonPour(Role.ADMIN))
                        .contentType("application/json").content("{pas du json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_ILLISIBLE"))
                .andExpect(jsonPath("$.statut").value(400));
    }

    @Test
    void statutInconnuDansLeCorps_renvoie400() throws Exception {
        mvc.perform(patch("/api/commandes/1/statut").header("Authorization", jetonPour(Role.ADMIN))
                        .contentType("application/json").content("{\"statut\":\"INCONNU\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_ILLISIBLE"));
    }

    @Test
    void statutInconnuDansLUrl_renvoie400() throws Exception {
        mvc.perform(get("/api/commandes/statut/INCONNU").header("Authorization", jetonPour(Role.COOK)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));
    }

    @Test
    void idNonNumerique_renvoie400() throws Exception {
        mvc.perform(get("/api/plats/abc").header("Authorization", jetonPour(Role.CLIENT)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));
    }

    @Test
    void methodeNonSupportee_renvoie405() throws Exception {
        mvc.perform(delete("/api/plats/1").header("Authorization", jetonPour(Role.ADMIN)))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHODE_NON_SUPPORTEE"));
    }

    @Test
    void platInexistant_renvoie404() throws Exception {
        mvc.perform(get("/api/plats/999999").header("Authorization", jetonPour(Role.CLIENT)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void utilisateurInexistant_renvoie404AvecMessage() throws Exception {
        mvc.perform(get("/api/users/999999").header("Authorization", jetonPour(Role.ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void validation_renvoie400AvecLesDetailsParChamp() throws Exception {
        mvc.perform(post("/api/plats").header("Authorization", jetonPour(Role.ADMIN))
                        .contentType("application/json").content("{\"nom\":\"\",\"prix\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DONNEES_INVALIDES"))
                .andExpect(jsonPath("$.details.nom").isNotEmpty())
                .andExpect(jsonPath("$.details.prix").isNotEmpty());
    }

    @Test
    void sansJeton_renvoie401Json() throws Exception {
        mvc.perform(get("/api/plats"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NON_AUTHENTIFIE"));
    }

    @Test
    void clientSurRouteAdmin_renvoie403Json() throws Exception {
        mvc.perform(get("/api/admin/cuisiniers").header("Authorization", jetonPour(Role.CLIENT)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void clientSurFileCuisine_renvoie403Json() throws Exception {
        mvc.perform(get("/api/commandes/file-cuisine").header("Authorization", jetonPour(Role.CLIENT)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }
}
