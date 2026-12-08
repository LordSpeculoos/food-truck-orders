package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.service.UserService;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@Transactional
class UserServiceTests {

	@Autowired UserService userService;
	@Autowired PasswordEncoder passwordEncoder;

	private String nomUnique() {
		return "user-" + UUID.randomUUID().toString().substring(0, 8);
	}

	@Test
	void registerUser_creeUnClientAvecMotDePasseEncode() {
		User user = userService.registerUser(nomUnique(), "motdepasse123");

		assertEquals(Role.CLIENT, user.getRole());
		assertNotEquals("motdepasse123", user.getMotDePasse());
		assertTrue(passwordEncoder.matches("motdepasse123", user.getMotDePasse()));
	}

	@Test
	void registerUser_refuseUnNomDejaPris() {
		String nom = nomUnique();
		userService.registerUser(nom, "motdepasse123");

		assertThrows(OperationInvalideException.class,
				() -> userService.registerUser(nom, "autremotdepasse"));
	}

	@Test
	void registerUser_refuseUnMotDePasseTropCourt() {
		assertThrows(OperationInvalideException.class,
				() -> userService.registerUser(nomUnique(), "court"));
	}

	@Test
	void registerUser_refuseUnNomTropCourtOuVide() {
		assertThrows(OperationInvalideException.class,
				() -> userService.registerUser("ab", "motdepasse123"));
		assertThrows(OperationInvalideException.class,
				() -> userService.registerUser(" ", "motdepasse123"));
	}

	@Test
	void getUserByUsername_trouveLUtilisateurInscrit() {
		String nom = nomUnique();
		User cree = userService.registerUser(nom, "motdepasse123");

		assertEquals(cree.getId(), userService.getUserByUsername(nom).orElseThrow().getId());
		assertFalse(userService.getUserById(-1L).isPresent());
	}

}
