package com.specu.food_truck_eater.exception;

// Trop de connexions ratées : réponse 429 avec le délai d'attente restant
public class TropDeTentativesException extends RuntimeException {

    private final long secondesRestantes;

    public TropDeTentativesException(long secondesRestantes) {
        super("Trop de tentatives de connexion, réessayez dans " + secondesRestantes + " seconde(s)");
        this.secondesRestantes = secondesRestantes;
    }

    public long getSecondesRestantes() {
        return secondesRestantes;
    }
}
