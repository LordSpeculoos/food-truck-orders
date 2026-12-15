package com.specu.food_truck_eater;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.exception.RessourceIntrouvableException;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.service.PlatRequest;
import com.specu.food_truck_eater.service.PlatService;

// Test unitaire : le repository est simulé (Mockito), aucune base n'est utilisée.
@ExtendWith(MockitoExtension.class)
class PlatServiceValidationTests {

    @Mock PlatRepository platRepository;

    private PlatService service;

    @BeforeEach
    void creerService() {
        service = new PlatService(platRepository);
    }

    @Test
    void creerPlat_nomVide_estRefuseSansToucherAuRepository() {
        assertThrows(OperationInvalideException.class,
                () -> service.creerPlat(new PlatRequest("  ", null, BigDecimal.TEN)));

        verifyNoInteractions(platRepository);
    }

    @Test
    void creerPlat_nomTropLong_estRefuse() {
        assertThrows(OperationInvalideException.class,
                () -> service.creerPlat(new PlatRequest("a".repeat(51), null, BigDecimal.TEN)));
    }

    @Test
    void creerPlat_prixNul_estRefuse() {
        assertThrows(OperationInvalideException.class,
                () -> service.creerPlat(new PlatRequest("Burger", null, null)));
    }

    @Test
    void creerPlat_prixZeroOuNegatif_estRefuse() {
        assertThrows(OperationInvalideException.class,
                () -> service.creerPlat(new PlatRequest("Burger", null, BigDecimal.ZERO)));
        assertThrows(OperationInvalideException.class,
                () -> service.creerPlat(new PlatRequest("Burger", null, new BigDecimal("-1"))));
    }

    @Test
    void creerPlat_valide_estSauvegardeDisponible() {
        when(platRepository.save(any(Plat.class))).thenAnswer(appel -> appel.getArgument(0));

        Plat cree = service.creerPlat(new PlatRequest("Burger", "Bœuf", new BigDecimal("9.50")));

        assertThat(cree.getNom()).isEqualTo("Burger");
        assertThat(cree.getPrix()).isEqualByComparingTo("9.50");
        assertThat(cree.isDisponible()).isTrue();
        verify(platRepository).save(any(Plat.class));
    }

    @Test
    void modifierPlat_planInconnu_leveRessourceIntrouvable() {
        when(platRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.modifierPlat(99L, new PlatRequest("Burger", null, BigDecimal.TEN)));
    }

    @Test
    void changerDisponibilite_metLePlatHorsMenu() {
        Plat burger = Plat.builder().id(1L).nom("Burger").prix(BigDecimal.TEN).build();
        when(platRepository.findByIdPourMiseAJour(1L)).thenReturn(Optional.of(burger));
        when(platRepository.save(any(Plat.class))).thenAnswer(appel -> appel.getArgument(0));

        Plat resultat = service.changerDisponibilite(1L, false);

        assertThat(resultat.isDisponible()).isFalse();
    }
}
