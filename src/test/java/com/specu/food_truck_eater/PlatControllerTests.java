package com.specu.food_truck_eater;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.security.JwtService;
import com.specu.food_truck_eater.service.UserService;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlatControllerTests {

    private static final String CORPS_PLAT =
            "{\"nom\":\"Burger test\",\"description\":\"Bœuf\",\"prix\":9.50}";

    @Autowired MockMvc mvc;
    @Autowired UserService userService;
    @Autowired JwtService jwtService;
    @Autowired PlatRepository platRepository;

    private String jetonPour(Role role) {
        String nom = "user-" + UUID.randomUUID().toString().substring(0, 8);
        userService.creerCompte(nom, "motdepasse123", role);
        return jwtService.genererToken(nom, role);
    }

    @Test
    void adminCreePlat_renvoie201EtLePlatEstEnBase() throws Exception {
        String jeton = jetonPour(Role.ADMIN);
        long avant = platRepository.count();

        MvcResult resultat = mvc.perform(post("/api/plats")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json")
                        .content(CORPS_PLAT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nom").value("Burger test"))
                .andReturn();

        assertThat(resultat.getResponse().getContentAsString()).isNotBlank();
        assertThat(platRepository.count()).isEqualTo(avant + 1);
    }

    @Test
    void cookCreePlat_renvoie201() throws Exception {
        String jeton = jetonPour(Role.COOK);

        mvc.perform(post("/api/plats")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json")
                        .content(CORPS_PLAT))
                .andExpect(status().isCreated());
    }

    @Test
    void clientNePeutPasCreerDePlat() throws Exception {
        String jeton = jetonPour(Role.CLIENT);
        long avant = platRepository.count();

        mvc.perform(post("/api/plats")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json")
                        .content(CORPS_PLAT))
                .andExpect(status().isForbidden());

        assertThat(platRepository.count()).isEqualTo(avant);
    }

    @Test
    void creationSansCorps_renvoie400() throws Exception {
        String jeton = jetonPour(Role.ADMIN);

        mvc.perform(post("/api/plats")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void prixNegatif_renvoie400() throws Exception {
        String jeton = jetonPour(Role.ADMIN);

        mvc.perform(post("/api/plats")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType("application/json")
                        .content("{\"nom\":\"Burger\",\"prix\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void platCreeApparaitDansLeMenu() throws Exception {
        String jeton = jetonPour(Role.ADMIN);
        mvc.perform(post("/api/plats")
                .header("Authorization", "Bearer " + jeton)
                .contentType("application/json")
                .content(CORPS_PLAT)).andExpect(status().isCreated());

        mvc.perform(get("/api/plats/tous").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom").value(org.hamcrest.Matchers.hasItem("Burger test")));
    }
}
