package com.specu.food_truck_eater.model;

public enum StatutCommande {
    EN_ATTENTE, EN_PREPARATION, PRETE, LIVREE;

    // Seule progression autorisée : le statut suivant dans l'enum, sans saut ni retour
    public boolean peutPasserA(StatutCommande suivant) {
        return suivant != null && suivant.ordinal() == ordinal() + 1;
    }
}
