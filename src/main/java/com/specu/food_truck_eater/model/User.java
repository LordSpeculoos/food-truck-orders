package com.specu.food_truck_eater.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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

    @NotBlank(message = "Le nom d'utilisateur est requis")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Le mot de passe est requis")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    @Column(name = "mot_de_passe", length = 100)
    private String motDePasse;

    @NotBlank(message = "Le rôle est requis")
    @Pattern(regexp = "CLIENT|COOK|ADMIN", message = "Le rôle doit être CLIENT ou COOK ou ADMIN")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}