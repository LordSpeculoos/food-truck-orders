package com.specu.food_truck_eater.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // À conserver uniquement si tu fais une authentification (sinon supprime ce champ).
    // Dans ce cas, stocke un hash (BCrypt), jamais le mot de passe en clair.
    @Column(name = "mot_de_passe", length = 100)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}