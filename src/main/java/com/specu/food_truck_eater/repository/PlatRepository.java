package com.specu.food_truck_eater.repository;

import com.specu.food_truck_eater.model.Plat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlatRepository extends JpaRepository<Plat, Long> {

    List<Plat> findByDisponibleTrue();
}
