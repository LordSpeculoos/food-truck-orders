package com.specu.food_truck_eater.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ligne_commande")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LigneCommande {

    @EmbeddedId
    @Builder.Default
    private LigneCommandeId id = new LigneCommandeId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("commandeId")
    @JoinColumn(name = "commande_id")
    private Commande commande;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("platId")
    @JoinColumn(name = "plat_id")
    private Plat plat;

    @Positive(message = "Quanité du plat erroné")
    @Column(nullable = false)
    private int quantite;

    // Prix figé au moment de la commande
    @Column(name = "prix_unitaire", nullable = false, precision = 8, scale = 2)
    private BigDecimal prixUnitaire;
}