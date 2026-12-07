package com.specu.food_truck_eater.service;

import java.math.BigDecimal;

public record PlatRequest(String nom, String description, BigDecimal prix) {
}
