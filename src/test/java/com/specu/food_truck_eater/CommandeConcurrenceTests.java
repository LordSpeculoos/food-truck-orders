package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.repository.UserRepository;
import com.specu.food_truck_eater.service.CommandeService;
import com.specu.food_truck_eater.service.LigneCommandeRequest;
import com.specu.food_truck_eater.service.PlatService;

// Pas de @Transactional au niveau test : on a besoin de vrais commits entre threads
@SpringBootTest
class CommandeConcurrenceTests {

	@Autowired CommandeService commandeService;
	@Autowired PlatService platService;
	@Autowired PlatRepository platRepository;
	@Autowired UserRepository userRepository;
	@Autowired PlatformTransactionManager transactionManager;

	@AfterEach
	void deconnecter() {
		SecurityContextHolder.clearContext();
	}

	private void connecter(String username, String role) {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
				username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
	}

	private Plat nouveauPlat() {
		return platRepository.save(Plat.builder()
				.nom("Plat-" + UUID.randomUUID().toString().substring(0, 6))
				.prix(new BigDecimal("9.50")).disponible(true).build());
	}

	private User nouveauClient() {
		return userRepository.save(User.builder()
				.username("c-" + UUID.randomUUID().toString().substring(0, 8))
				.motDePasse("motdepasse123").role(Role.CLIENT).build());
	}

	@Test
	void gestionnaireDeTransactionEstDejaConfigure() {
		assertNotNull(transactionManager);
	}

	@Test
	void changerDisponibilite_attendLaFinDeLaTransactionQuiTientLePlat() throws Exception {
		Plat plat = nouveauPlat();
		CountDownLatch verrouPris = new CountDownLatch(1);
		ExecutorService pool = Executors.newSingleThreadExecutor();
		try {
			// Simule une commande en cours : tient le verrou du plat 600 ms
			Future<?> commandeEnCours = pool.submit(() -> new TransactionTemplate(transactionManager).executeWithoutResult(t -> {
				platRepository.findByIdPourMiseAJour(plat.getId()).orElseThrow();
				verrouPris.countDown();
				try {
					Thread.sleep(600);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}));
			assertTrue(verrouPris.await(5, TimeUnit.SECONDS));

			connecter("cuisine", "COOK");
			long debut = System.nanoTime();
			platService.changerDisponibilite(plat.getId(), false);
			long attenteMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - debut);

			commandeEnCours.get(5, TimeUnit.SECONDS);
			assertTrue(attenteMs >= 400, "le changement aurait dû attendre le verrou, attente = " + attenteMs + " ms");
		} finally {
			pool.shutdownNow();
		}
	}

	@Test
	void passerCommande_refuseUnPlatMisHorsMenu() {
		Plat plat = nouveauPlat();
		User client = nouveauClient();

		connecter("cuisine", "COOK");
		platService.changerDisponibilite(plat.getId(), false);

		connecter(client.getUsername(), "CLIENT");
		assertThrows(OperationInvalideException.class, () -> commandeService.passerCommande(
				client.getId(), List.of(new LigneCommandeRequest(plat.getId(), 1))));
	}

	@Test
	void commandesCroisees_neSInterbloquentPas() throws Exception {
		Plat a = nouveauPlat();
		Plat b = nouveauPlat();
		User client = nouveauClient();
		ExecutorService pool = Executors.newFixedThreadPool(2);
		try {
			Future<?> f1 = pool.submit(() -> {
				connecter(client.getUsername(), "CLIENT");
				for (int i = 0; i < 20; i++) {
					commandeService.passerCommande(client.getId(),
							List.of(new LigneCommandeRequest(a.getId(), 1), new LigneCommandeRequest(b.getId(), 1)));
				}
			});
			Future<?> f2 = pool.submit(() -> {
				connecter(client.getUsername(), "CLIENT");
				for (int i = 0; i < 20; i++) {
					commandeService.passerCommande(client.getId(),
							List.of(new LigneCommandeRequest(b.getId(), 1), new LigneCommandeRequest(a.getId(), 1)));
				}
			});
			f1.get(20, TimeUnit.SECONDS);
			f2.get(20, TimeUnit.SECONDS);
			connecter(client.getUsername(), "CLIENT");
			assertEquals(40, commandeService.getHistorique(client.getId()).size());
		} finally {
			pool.shutdownNow();
		}
	}
}
