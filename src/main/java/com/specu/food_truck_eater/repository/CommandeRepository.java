package com.specu.food_truck_eater.repository;

import com.specu.food_truck_eater.model.Commande;
import com.specu.food_truck_eater.model.StatutCommande;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    // File de la cuisine : les plus anciennes d'abord, lignes chargées pour éviter le N+1
    @EntityGraph(attributePaths = "lignes")
    List<Commande> findByStatutOrderByHeureDePassationAsc(StatutCommande statut);

    @EntityGraph(attributePaths = "lignes")
    List<Commande> findByStatutInOrderByHeureDePassationAsc(Collection<StatutCommande> statuts);

    boolean existsByIdAndUserUsername(Long id, String username);

    // Historique d'un client : les plus récentes d'abord
    @EntityGraph(attributePaths = "lignes")
    List<Commande> findByUserIdOrderByHeureDePassationDesc(Long userId);
}
