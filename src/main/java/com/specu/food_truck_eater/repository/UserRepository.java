package com.specu.food_truck_eater.repository;

import com.specu.food_truck_eater.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByIdAndUsername(Long id, String username);
}
