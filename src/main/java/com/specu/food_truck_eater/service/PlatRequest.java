package com.specu.food_truck_eater.service;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PlatRequest(
        @NotBlank(message = "Le nom du plat est requis")
        @Size(max = 50, message = "Le nom du plat doit contenir au plus 50 caractères") String nom,
        @Size(max = 500, message = "La description doit contenir au plus 500 caractères") String description,
        @NotNull(message = "Le prix est requis")
        @Positive(message = "Le prix doit être supérieur à 0")
        @Digits(integer = 6, fraction = 2, message = "Le prix doit avoir au plus 6 chiffres et 2 décimales") BigDecimal prix) {
}
