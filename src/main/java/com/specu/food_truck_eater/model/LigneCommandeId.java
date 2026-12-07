package com.specu.food_truck_eater.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class LigneCommandeId implements Serializable {

    @Column(name = "commande_id")
    private Long commandeId;

    @Column(name = "plat_id")
    private Long platId;
}