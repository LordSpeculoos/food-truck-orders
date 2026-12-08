package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.UserRepository;
import com.specu.food_truck_eater.service.UserService;
import com.specu.food_truck_eater.service.UtilisateurDetailsService;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthentificationHttpTests {

	@Autowired UtilisateurDetailsService utilisateurDetailsService;
	@Autowired UserRepository userRepository;
	@Autowired UserService userService;
	@Autowired PasswordEncoder passwordEncoder;
	@Autowired MockMvc mvc;

	private String nomUnique() {
		return "user-" + UUID.randomUUID().toString().substring(0, 8);
	}

	@Test
	void loadUserByUsername_donneLeRoleCommeAutorite() {
		String nom = nomUnique();
		userService.registerUser(nom, "motdepasse123");
		User cuisinier = userRepository.findByUsername(nom).orElseThrow();
		cuisinier.setRole(Role.COOK);
		userRepository.save(cuisinier);

		UserDetails details = utilisateurDetailsService.loadUserByUsername(nom);

		assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_COOK")));
		assertTrue(passwordEncoder.matches("motdepasse123", details.getPassword()));
	}

	@Test
	void loadUserByUsername_refuseUnUtilisateurInconnu() {
		assertThrows(UsernameNotFoundException.class,
				() -> utilisateurDetailsService.loadUserByUsername("inconnu-" + UUID.randomUUID()));
	}

	@Test
	void httpBasic_connecteUnUtilisateurInscrit() throws Exception {
		String nom = nomUnique();
		userService.registerUser(nom, "motdepasse123");

		mvc.perform(get("/api/users").with(httpBasic(nom, "motdepasse123")))
				.andExpect(status().isOk());
	}

	@Test
	void httpBasic_refuseUnMauvaisMotDePasse() throws Exception {
		String nom = nomUnique();
		userService.registerUser(nom, "motdepasse123");

		mvc.perform(get("/api/users").with(httpBasic(nom, "mauvais-mot-de-passe")))
				.andExpect(status().isUnauthorized());
	}

}
