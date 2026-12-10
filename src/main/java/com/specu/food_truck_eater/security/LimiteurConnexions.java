package com.specu.food_truck_eater.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.specu.food_truck_eater.exception.TropDeTentativesException;

// Limite les connexions ratées par nom d'utilisateur : 5 jetons (essais) ; une fois épuisés,
// le compte est bloqué 1 minute après le dernier échec, puis les 5 jetons sont rendus.
// Un nom inexistant est compté comme un nom existant, pour ne pas révéler quels comptes existent.
// Un login réussi remet les jetons à zéro. État en mémoire : remis à zéro au redémarrage de l'API.
@Component
public class LimiteurConnexions {

    static final int ESSAIS_MAX = 5;
    static final Duration COOLDOWN = Duration.ofMinutes(1);

    private record Etat(int echecs, Instant dernierEchec) {
        boolean expire(Instant maintenant) {
            return !maintenant.isBefore(dernierEchec.plus(COOLDOWN));
        }
    }

    private final ConcurrentHashMap<String, Etat> etats = new ConcurrentHashMap<>();
    private final Clock horloge;

    @Autowired
    public LimiteurConnexions() {
        this(Clock.systemUTC());
    }

    // Horloge injectable pour les tests
    public LimiteurConnexions(Clock horloge) {
        this.horloge = horloge;
    }

    // À appeler avant de vérifier le mot de passe : lève TropDeTentativesException si les jetons sont épuisés
    public void verifier(String username) {
        Etat etat = etats.get(cle(username));
        Instant maintenant = horloge.instant();
        if (etat != null && etat.echecs() >= ESSAIS_MAX && !etat.expire(maintenant)) {
            long restantMs = Duration.between(maintenant, etat.dernierEchec().plus(COOLDOWN)).toMillis();
            long secondes = (restantMs + 999) / 1000; // arrondi au supérieur
            throw new TropDeTentativesException(secondes);
        }
    }

    // Consomme un jeton après une connexion ratée
    public void enregistrerEchec(String username) {
        Instant maintenant = horloge.instant();
        etats.values().removeIf(e -> e.expire(maintenant)); // nettoie les anciens comptes
        etats.merge(cle(username), new Etat(1, maintenant),
                (ancien, nouveau) -> new Etat(ancien.expire(maintenant) ? 1 : ancien.echecs() + 1, maintenant));
    }

    public void reinitialiser(String username) {
        etats.remove(cle(username));
    }

    private String cle(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
