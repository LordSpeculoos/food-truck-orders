package com.specu.food_truck_eater;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Vérifie les règles HTTP : l'inscription est publique, le reste demande une authentification.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InscriptionHttpTests {

	@Autowired MockMvc mvc;

	@Test
	void register_estPublic() throws Exception {
		String nom = "user-" + UUID.randomUUID().toString().substring(0, 8);
		String corps = "{\"username\":\"" + nom + "\",\"motDePasse\":\"motdepasse123\"}";

		mvc.perform(post("/api/users/register").contentType("application/json").content(corps))
				.andExpect(status().isOk());
	}

	@Test
	void listeDesUtilisateurs_exigeUneAuthentification() throws Exception {
		mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
	}

}
