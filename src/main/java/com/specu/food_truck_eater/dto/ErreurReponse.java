package com.specu.food_truck_eater.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

// Format unique de toutes les erreurs de l'API ; "code" est stable, "message" est lisible, "details" liste champ -> message
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErreurReponse(int statut, String code, String message, Map<String, String> details) {

    public static ErreurReponse de(int statut, String code, String message) {
        return new ErreurReponse(statut, code, message, null);
    }
}
