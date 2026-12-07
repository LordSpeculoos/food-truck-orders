package com.specu.food_truck_eater.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "plats")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Plat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du plat est requis")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 500)
    private String description;

    @NotNull(message = "Le prix est requis")
    @Positive(message = "Le prix doit être supérieur à 0")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prix;

    @Column(nullable = false)
    @Builder.Default
    private boolean disponible = true;
}