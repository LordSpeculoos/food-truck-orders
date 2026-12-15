package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.event.StatutCommandeChange;
import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.exception.RessourceIntrouvableException;
import com.specu.food_truck_eater.model.Commande;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.StatutCommande;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.repository.UserRepository;
import com.specu.food_truck_eater.service.CommandeService;
import com.specu.food_truck_eater.service.LigneCommandeRequest;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@Transactional
@RecordApplicationEvents
class CommandeServiceTests {

	@Autowired CommandeService commandeService;
	@Autowired UserRepository userRepository;
	@Autowired PlatRepository platRepository;
	@Autowired ApplicationEvents evenements;

	@AfterEach
	void deconnecter() {
		SecurityContextHolder.clearContext();
	}

	// Simule l'utilisateur connecté (username + rôle), sans passer par un login HTTP
	private void connecter(String username, String role) {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
				username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
	}

	private User nouvelUtilisateur() {
		String nom = "user-" + UUID.randomUUID().toString().substring(0, 8);
		return userRepository.save(User.builder()
				.username(nom).motDePasse("motdepasse123").role(Role.CLIENT).build());
	}

	// Connecte un client comme propriétaire de son propre compte
	private User clientConnecte() {
		User user = nouvelUtilisateur();
		connecter(user.getUsername(), "CLIENT");
		return user;
	}

	private Plat nouveauPlat(String nom, String prix, boolean disponible) {
		return platRepository.save(Plat.builder()
				.nom(nom).prix(new BigDecimal(prix)).disponible(disponible).build());
	}

	@Test
	void passerCommande_fusionneLesDoublonsEtCalculeLeTotal() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Plat frites = nouveauPlat("Frites", "3.00", true);

		Commande commande = commandeService.passerCommande(user.getId(), List.of(
				new LigneCommandeRequest(burger.getId(), 2),
				new LigneCommandeRequest(burger.getId(), 1),
				new LigneCommandeRequest(frites.getId(), 1)));

		assertEquals(2, commande.getLignes().size());
		assertEquals(StatutCommande.EN_ATTENTE, commande.getStatut());
		// 3 burgers à 9.50 + 1 frites à 3.00
		assertEquals(0, new BigDecimal("31.50").compareTo(commande.getMontantTotal()));
	}

	@Test
	void passerCommande_figeLePrixAuMomentDeLaCommande() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);

		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		burger.setPrix(new BigDecimal("12.00"));

		assertEquals(0, new BigDecimal("9.50").compareTo(commande.getLignes().get(0).getPrixUnitaire()));
	}

	@Test
	void passerCommande_refuseUnPlatIndisponible() {
		User user = clientConnecte();
		Plat indispo = nouveauPlat("Tacos", "8.00", false);

		assertThrows(OperationInvalideException.class, () -> commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(indispo.getId(), 1))));
	}

	@Test
	void passerCommande_refuseUneListeVide() {
		User user = clientConnecte();

		assertThrows(OperationInvalideException.class,
				() -> commandeService.passerCommande(user.getId(), List.of()));
	}

	@Test
	void passerCommande_refuseUneQuantiteNulle() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);

		assertThrows(OperationInvalideException.class, () -> commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 0))));
	}

	@Test
	void passerCommande_refuseUnUtilisateurInconnu() {
		connecter("admin-test", "ADMIN");
		Plat burger = nouveauPlat("Burger", "9.50", true);

		assertThrows(RessourceIntrouvableException.class, () -> commandeService.passerCommande(-1L,
				List.of(new LigneCommandeRequest(burger.getId(), 1))));
	}

	@Test
	void passerCommande_refuseUnClientPourUnAutreUtilisateur() {
		User autre = nouvelUtilisateur();
		clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);

		assertThrows(AccessDeniedException.class, () -> commandeService.passerCommande(autre.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1))));
	}

	@Test
	void getFileCuisine_contientLesCommandesEnAttenteTrieesParDate() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		List<LigneCommandeRequest> lignes = List.of(new LigneCommandeRequest(burger.getId(), 1));

		Commande premiere = commandeService.passerCommande(user.getId(), lignes);
		Commande seconde = commandeService.passerCommande(user.getId(), lignes);
		Commande livree = commandeService.passerCommande(user.getId(), lignes);
		connecter("cuisine-test", "COOK");
		commandeService.changerStatut(livree.getId(), StatutCommande.EN_PREPARATION);
		commandeService.changerStatut(livree.getId(), StatutCommande.PRETE);
		commandeService.changerStatut(livree.getId(), StatutCommande.LIVREE);

		List<Commande> file = commandeService.getFileCuisine();

		assertTrue(file.stream().anyMatch(c -> c.getId().equals(premiere.getId())));
		assertTrue(file.stream().anyMatch(c -> c.getId().equals(seconde.getId())));
		assertTrue(file.stream().noneMatch(c -> c.getId().equals(livree.getId())));
		for (int i = 1; i < file.size(); i++) {
			assertTrue(!file.get(i - 1).getHeureDePassation().isAfter(file.get(i).getHeureDePassation()));
		}
	}

	@Test
	void passerCommande_publieLaNouvelleCommandePourLaCuisine() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);

		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		assertTrue(evenements.stream(StatutCommandeChange.class).anyMatch(e ->
				e.commande().id().equals(commande.getId()) && e.commande().statut() == StatutCommande.EN_ATTENTE));
	}

	// Commande du client connecté, amenée au statut demandé par la cuisine, puis le client est reconnecté
	private Commande commandeAuStatut(User user, StatutCommande... etapes) {
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));
		connecter("cuisine-test", "COOK");
		for (StatutCommande etape : etapes) {
			commandeService.changerStatut(commande.getId(), etape);
		}
		connecter(user.getUsername(), "CLIENT");
		return commande;
	}

	@Test
	void validerLivraison_leProprietairePasseUneCommandePreteEnLivree() {
		User user = clientConnecte();
		Commande commande = commandeAuStatut(user, StatutCommande.EN_PREPARATION, StatutCommande.PRETE);

		Commande livree = commandeService.validerLivraison(commande.getId());

		assertEquals(StatutCommande.LIVREE, livree.getStatut());
	}

	@Test
	void validerLivraison_refuseUneCommandeNonPrete() {
		User user = clientConnecte();
		Commande commande = commandeAuStatut(user, StatutCommande.EN_PREPARATION);

		assertThrows(OperationInvalideException.class, () -> commandeService.validerLivraison(commande.getId()));
	}

	@Test
	void validerLivraison_refuseUnAutreClient() {
		User proprietaire = clientConnecte();
		Commande commande = commandeAuStatut(proprietaire, StatutCommande.EN_PREPARATION, StatutCommande.PRETE);
		User autre = nouvelUtilisateur();
		connecter(autre.getUsername(), "CLIENT");

		assertThrows(AccessDeniedException.class, () -> commandeService.validerLivraison(commande.getId()));
	}

	@Test
	void changerStatut_resteInterditAuClient() {
		User user = clientConnecte();
		Commande commande = commandeAuStatut(user, StatutCommande.EN_PREPARATION, StatutCommande.PRETE);

		assertThrows(AccessDeniedException.class,
				() -> commandeService.changerStatut(commande.getId(), StatutCommande.LIVREE));
	}

	@Test
	void getCommandesParStatut_neRenvoieQueLeStatutDemande() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		List<LigneCommandeRequest> lignes = List.of(new LigneCommandeRequest(burger.getId(), 1));

		Commande enAttente = commandeService.passerCommande(user.getId(), lignes);
		Commande prete = commandeService.passerCommande(user.getId(), lignes);
		connecter("cuisine-test", "COOK");
		commandeService.changerStatut(prete.getId(), StatutCommande.EN_PREPARATION);
		commandeService.changerStatut(prete.getId(), StatutCommande.PRETE);

		List<Commande> pretes = commandeService.getCommandesParStatut(StatutCommande.PRETE);

		assertTrue(pretes.stream().anyMatch(c -> c.getId().equals(prete.getId())));
		assertTrue(pretes.stream().noneMatch(c -> c.getId().equals(enAttente.getId())));
	}

	@Test
	void getCommandesParStatut_refuseUnClient() {
		clientConnecte();

		assertThrows(AccessDeniedException.class, () -> commandeService.getCommandesParStatut(StatutCommande.PRETE));
	}

	@Test
	void getFileCuisine_refuseUnClient() {
		clientConnecte();

		assertThrows(AccessDeniedException.class, () -> commandeService.getFileCuisine());
	}

	@Test
	void changerStatut_suitLaProgressionValide() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		connecter("cuisine-test", "COOK");
		commandeService.changerStatut(commande.getId(), StatutCommande.EN_PREPARATION);
		commandeService.changerStatut(commande.getId(), StatutCommande.PRETE);
		Commande finale = commandeService.changerStatut(commande.getId(), StatutCommande.LIVREE);

		assertEquals(StatutCommande.LIVREE, finale.getStatut());
	}

	@Test
	void changerStatut_refuseUnSautDeStatut() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		connecter("cuisine-test", "COOK");
		assertThrows(OperationInvalideException.class,
				() -> commandeService.changerStatut(commande.getId(), StatutCommande.LIVREE));
	}

	@Test
	void changerStatut_refuseUnRetourArriereEtLeMemeStatutPourLaCuisine() {
		User user = clientConnecte();
		Commande commande = commandeAuStatut(user, StatutCommande.EN_PREPARATION);

		connecter("cuisine-test", "COOK");
		assertThrows(OperationInvalideException.class,
				() -> commandeService.changerStatut(commande.getId(), StatutCommande.EN_ATTENTE));
		assertThrows(OperationInvalideException.class,
				() -> commandeService.changerStatut(commande.getId(), StatutCommande.EN_PREPARATION));
	}

	@Test
	void changerStatut_adminPeutSauterEtRevenirEnArriere() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		connecter("admin-test", "ADMIN");
		assertEquals(StatutCommande.LIVREE,
				commandeService.changerStatut(commande.getId(), StatutCommande.LIVREE).getStatut());
		assertEquals(StatutCommande.EN_ATTENTE,
				commandeService.changerStatut(commande.getId(), StatutCommande.EN_ATTENTE).getStatut());
	}

	@Test
	void passerCommande_demarreToujoursEnAttente() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		assertEquals(StatutCommande.EN_ATTENTE, commande.getStatut());
	}

	@Test
	void peutPasserA_n_autoriseQueLeStatutSuivant() {
		for (StatutCommande a : StatutCommande.values()) {
			for (StatutCommande b : StatutCommande.values()) {
				assertEquals(b.ordinal() == a.ordinal() + 1, a.peutPasserA(b), a + " -> " + b);
			}
		}
	}

	@Test
	void changerStatut_refuseUnClient() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(user.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));

		assertThrows(AccessDeniedException.class,
				() -> commandeService.changerStatut(commande.getId(), StatutCommande.EN_PREPARATION));
	}

	@Test
	void getCommande_clientVoitSaCommandeMaisPasCelleDUnAutre() {
		User proprietaire = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		Commande commande = commandeService.passerCommande(proprietaire.getId(),
				List.of(new LigneCommandeRequest(burger.getId(), 1)));
		assertEquals(commande.getId(), commandeService.getCommande(commande.getId()).getId());

		clientConnecte();
		assertThrows(AccessDeniedException.class, () -> commandeService.getCommande(commande.getId()));
	}

	@Test
	void getCommande_refuseUnIdInconnu() {
		connecter("cuisine-test", "COOK");

		assertThrows(RessourceIntrouvableException.class, () -> commandeService.getCommande(-1L));
	}

	@Test
	void getHistorique_clientNeVoitQueSonHistorique() {
		User user = clientConnecte();
		Plat burger = nouveauPlat("Burger", "9.50", true);
		commandeService.passerCommande(user.getId(), List.of(new LigneCommandeRequest(burger.getId(), 1)));
		assertEquals(1, commandeService.getHistorique(user.getId()).size());

		clientConnecte();
		assertThrows(AccessDeniedException.class, () -> commandeService.getHistorique(user.getId()));
	}

}
