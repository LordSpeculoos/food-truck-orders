package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.UserRepository;
import com.specu.food_truck_eater.service.AdministrateurBootstrap;
import com.specu.food_truck_eater.service.UserService;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@Transactional
class AdministrateurBootstrapTests {

	@Autowired UserRepository userRepository;
	@Autowired UserService userService;
	@Autowired PasswordEncoder passwordEncoder;

	private String nomUnique() {
		return "admin-" + UUID.randomUUID().toString().substring(0, 8);
	}

	@Test
	void run_creeLAdminSiLesVariablesSontDefinies() {
		String nom = nomUnique();
		new AdministrateurBootstrap(userRepository, userService, nom, "motdepasse123").run(null);

		User admin = userRepository.findByUsername(nom).orElseThrow();
		assertEquals(Role.ADMIN, admin.getRole());
		assertTrue(passwordEncoder.matches("motdepasse123", admin.getMotDePasse()));
	}

	@Test
	void run_neFaitRienSiLesVariablesSontVides() {
		String nom = nomUnique();
		new AdministrateurBootstrap(userRepository, userService, "", "").run(null);

		assertFalse(userRepository.existsByUsername(nom));
	}

	@Test
	void run_neRecreePasUnAdminExistantNiNeChangeSonMotDePasse() {
		String nom = nomUnique();
		new AdministrateurBootstrap(userRepository, userService, nom, "motdepasse123").run(null);
		String hashInitial = userRepository.findByUsername(nom).orElseThrow().getMotDePasse();

		new AdministrateurBootstrap(userRepository, userService, nom, "autremotdepasse").run(null);

		User admin = userRepository.findByUsername(nom).orElseThrow();
		assertEquals(hashInitial, admin.getMotDePasse());
		assertEquals(Role.ADMIN, admin.getRole());
	}

}
