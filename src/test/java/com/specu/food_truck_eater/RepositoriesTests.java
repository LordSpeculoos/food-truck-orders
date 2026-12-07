package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.Commande;
import com.specu.food_truck_eater.model.LigneCommande;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.StatutCommande;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.CommandeRepository;
import com.specu.food_truck_eater.repository.LigneCommandeRepository;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.repository.UserRepository;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@Transactional
class RepositoriesTests {

	@Autowired UserRepository userRepository;
	@Autowired PlatRepository platRepository;
	@Autowired CommandeRepository commandeRepository;
	@Autowired LigneCommandeRepository ligneCommandeRepository;
	@Autowired EntityManager em;

	private User nouvelUtilisateur() {
		String nom = "user-" + UUID.randomUUID().toString().substring(0, 8);
		return userRepository.save(User.builder()
				.username(nom).motDePasse("motdepasse123").role(Role.CLIENT).build());
	}

	private Plat nouveauPlat(boolean disponible) {
		return platRepository.save(Plat.builder()
				.nom("Burger").prix(new BigDecimal("9.50")).disponible(disponible).build());
	}

	@Test
	void userRepository_trouveParUsername() {
		User user = nouvelUtilisateur();
		assertTrue(userRepository.existsByUsername(user.getUsername()));
		assertEquals(user.getId(), userRepository.findByUsername(user.getUsername()).orElseThrow().getId());
		assertFalse(userRepository.existsByUsername("inconnu-" + UUID.randomUUID()));
	}

	@Test
	void platRepository_neRetourneQueLesPlatsDisponibles() {
		Plat dispo = nouveauPlat(true);
		Plat indispo = nouveauPlat(false);
		List<Long> ids = platRepository.findByDisponibleTrue().stream().map(Plat::getId).toList();
		assertTrue(ids.contains(dispo.getId()));
		assertFalse(ids.contains(indispo.getId()));
	}

	@Test
	void commandeEtLignes_sontPersistesEtRelus() {
		User user = nouvelUtilisateur();
		Plat plat = nouveauPlat(true);

		Commande commande = Commande.builder().user(user).build();
		commande.ajouterLigne(LigneCommande.builder()
				.commande(commande).plat(plat).quantite(2).prixUnitaire(new BigDecimal("9.50")).build());
		commandeRepository.save(commande);
		em.flush();
		em.clear();

		List<Commande> enAttente = commandeRepository
				.findByStatutOrderByHeureDePassationAsc(StatutCommande.EN_ATTENTE);
		Commande relue = enAttente.stream()
				.filter(c -> c.getId().equals(commande.getId())).findFirst().orElseThrow();
		assertEquals(1, relue.getLignes().size());
		assertEquals(0, new BigDecimal("19.00").compareTo(relue.getMontantTotal()));

		assertEquals(1, commandeRepository.findByUserIdOrderByHeureDePassationDesc(user.getId()).size());
		assertEquals(1, ligneCommandeRepository.findByCommandeId(commande.getId()).size());
	}

}
