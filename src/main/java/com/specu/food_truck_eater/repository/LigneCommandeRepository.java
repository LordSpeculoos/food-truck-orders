package com.specu.food_truck_eater.repository;

import com.specu.food_truck_eater.model.LigneCommande;
import com.specu.food_truck_eater.model.LigneCommandeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, LigneCommandeId> {

    List<LigneCommande> findByCommandeId(Long commandeId);
}
