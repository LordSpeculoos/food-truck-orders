package com.specu.food_truck_eater;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.specu.food_truck_eater.dto.CommandeResponse;
import com.specu.food_truck_eater.model.Commande;
import com.specu.food_truck_eater.model.LigneCommande;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.model.StatutCommande;
import com.specu.food_truck_eater.model.User;

// Test unitaire du mapping entité -> DTO : aucune base, objets construits à la main.
class CommandeResponseTests {

    @Test
    void depuis_copieLesChampsEtCalculeLeMontant() {
        User chef = User.builder().username("client1").motDePasse("hash").build();
        Plat burger = Plat.builder().id(1L).nom("Burger").prix(new BigDecimal("9.00")).build();
        Commande commande = Commande.builder().id(42L).user(chef).build();
        commande.ajouterLigne(LigneCommande.builder()
                .plat(burger).quantite(2).prixUnitaire(new BigDecimal("9.00")).build());

        CommandeResponse reponse = CommandeResponse.depuis(commande);

        assertThat(reponse.id()).isEqualTo(42L);
        assertThat(reponse.username()).isEqualTo("client1");
        assertThat(reponse.statut()).isEqualTo(StatutCommande.EN_ATTENTE);
        assertThat(reponse.montantTotal()).isEqualByComparingTo("18.00");
        assertThat(reponse.lignes()).hasSize(1);
        assertThat(reponse.lignes().get(0).nomPlat()).isEqualTo("Burger");
        assertThat(reponse.lignes().get(0).quantite()).isEqualTo(2);
    }

    @Test
    void depuis_neContientPasLeMotDePasse() {
        User chef = User.builder().username("client1").motDePasse("hash-secret").build();
        Commande commande = Commande.builder().id(1L).user(chef).build();

        CommandeResponse reponse = CommandeResponse.depuis(commande);

        assertThat(reponse.toString()).doesNotContain("hash-secret");
    }
}
