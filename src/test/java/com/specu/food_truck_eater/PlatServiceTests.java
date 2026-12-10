package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.exception.RessourceIntrouvableException;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.service.PlatRequest;
import com.specu.food_truck_eater.service.PlatService;

// Chaque test est annulé en fin d'exécution (@Transactional) : la base n'est pas polluée.
@SpringBootTest
@Transactional
class PlatServiceTests {

	@Autowired PlatService platService;

	@AfterEach
	void deconnecter() {
		SecurityContextHolder.clearContext();
	}

	private void connecter(String username, String role) {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
				username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
	}

	private Plat creerBurgerEnTantQueCuisine() {
		connecter("cuisine-test", "COOK");
		return platService.creerPlat(new PlatRequest("Burger", "Boeuf, cheddar", new BigDecimal("9.50")));
	}

	@Test
	void creerPlat_estDisponibleParDefaut() {
		Plat plat = creerBurgerEnTantQueCuisine();

		assertTrue(plat.getId() != null);
		assertTrue(plat.isDisponible());
		assertEquals(0, new BigDecimal("9.50").compareTo(plat.getPrix()));
	}

	@Test
	void creerPlat_refuseUnPrixNulOuNegatif() {
		connecter("cuisine-test", "COOK");

		assertThrows(OperationInvalideException.class, () -> platService.creerPlat(
				new PlatRequest("Burger", null, BigDecimal.ZERO)));
		assertThrows(OperationInvalideException.class, () -> platService.creerPlat(
				new PlatRequest("Burger", null, new BigDecimal("-1.00"))));
		assertThrows(OperationInvalideException.class, () -> platService.creerPlat(
				new PlatRequest("Burger", null, null)));
	}

	@Test
	void creerPlat_refuseUnNomVide() {
		connecter("cuisine-test", "COOK");

		assertThrows(OperationInvalideException.class, () -> platService.creerPlat(
				new PlatRequest("  ", null, new BigDecimal("5.00"))));
	}

	@Test
	void creerPlat_refuseUnClient() {
		connecter("client-test", "CLIENT");

		assertThrows(AccessDeniedException.class, () -> platService.creerPlat(
				new PlatRequest("Burger", null, new BigDecimal("9.50"))));
	}

	@Test
	void modifierPlat_metAJourLesChampsSansToucherLaDisponibilite() {
		Plat plat = creerBurgerEnTantQueCuisine();
		platService.changerDisponibilite(plat.getId(), false);

		Plat modifie = platService.modifierPlat(plat.getId(),
				new PlatRequest("Double burger", "Deux steaks", new BigDecimal("12.00")));

		assertEquals("Double burger", modifie.getNom());
		assertEquals("Deux steaks", modifie.getDescription());
		assertEquals(0, new BigDecimal("12.00").compareTo(modifie.getPrix()));
		assertFalse(modifie.isDisponible());
	}

	@Test
	void modifierPlat_refuseUnIdInconnu() {
		connecter("cuisine-test", "COOK");

		assertThrows(RessourceIntrouvableException.class, () -> platService.modifierPlat(-1L,
				new PlatRequest("Burger", null, new BigDecimal("9.50"))));
	}

	@Test
	void changerDisponibilite_retireDuMenuEtLeRemet() {
		Plat plat = creerBurgerEnTantQueCuisine();

		platService.changerDisponibilite(plat.getId(), false);
		connecter("client-test", "CLIENT");
		assertTrue(platService.getMenu().stream().anyMatch(p -> p.getId().equals(plat.getId()) && !p.isDisponible()));

		connecter("cuisine-test", "COOK");
		platService.changerDisponibilite(plat.getId(), true);
		connecter("client-test", "CLIENT");
		assertTrue(platService.getMenu().stream().anyMatch(p -> p.getId().equals(plat.getId()) && p.isDisponible()));
	}

	@Test
	void getTousLesPlats_incluLesIndisponibles() {
		Plat plat = creerBurgerEnTantQueCuisine();
		platService.changerDisponibilite(plat.getId(), false);

		assertTrue(platService.getTousLesPlats().stream().anyMatch(p -> p.getId().equals(plat.getId())));
	}

	@Test
	void getTousLesPlats_refuseUnClient() {
		connecter("client-test", "CLIENT");

		assertThrows(AccessDeniedException.class, () -> platService.getTousLesPlats());
	}

	@Test
	void getPlat_refuseUnIdInconnu() {
		connecter("client-test", "CLIENT");

		assertThrows(RessourceIntrouvableException.class, () -> platService.getPlat(-1L));
	}

}
