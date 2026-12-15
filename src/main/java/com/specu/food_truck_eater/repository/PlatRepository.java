package com.specu.food_truck_eater.repository;

import com.specu.food_truck_eater.model.Plat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlatRepository extends JpaRepository<Plat, Long> {

    List<Plat> findByDisponibleTrue();

    // SELECT ... FOR UPDATE : sérialise commande et changement de disponibilité sur un même plat
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Plat p where p.id = :id")
    Optional<Plat> findByIdPourMiseAJour(@Param("id") Long id);
}
