package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.specu.food_truck_eater.exception.TropDeTentativesException;
import com.specu.food_truck_eater.security.LimiteurConnexions;

class LimiteurConnexionsTests {

    // Horloge réglable pour avancer le temps sans attendre
    static class HorlogeReglable extends Clock {
        private Instant maintenant = Instant.parse("2026-01-01T10:00:00Z");

        void avancer(Duration duree) {
            maintenant = maintenant.plus(duree);
        }

        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return maintenant; }
    }

    private final HorlogeReglable horloge = new HorlogeReglable();
    private final LimiteurConnexions limiteur = new LimiteurConnexions(horloge);

    private void rater(String nom, int fois) {
        for (int i = 0; i < fois; i++) {
            limiteur.verifier(nom);
            limiteur.enregistrerEchec(nom);
        }
    }

    @Test
    void autorise5EssaisPuisBloque() {
        rater("alice", 5);

        TropDeTentativesException e = assertThrows(TropDeTentativesException.class, () -> limiteur.verifier("alice"));
        assertEquals(60, e.getSecondesRestantes());
    }

    @Test
    void quatreEchecsNeBloquentPas() {
        rater("alice", 4);

        assertDoesNotThrow(() -> limiteur.verifier("alice"));
    }

    @Test
    void leBlocageDureUneMinute() {
        rater("alice", 5);

        horloge.avancer(Duration.ofSeconds(59));
        assertThrows(TropDeTentativesException.class, () -> limiteur.verifier("alice"));

        horloge.avancer(Duration.ofSeconds(1));
        assertDoesNotThrow(() -> limiteur.verifier("alice"));
    }

    @Test
    void lesJetonsSontRendusApresLeCooldown() {
        rater("alice", 5);
        horloge.avancer(Duration.ofMinutes(1));

        rater("alice", 4); // 5 nouveaux essais disponibles, pas 1

        assertDoesNotThrow(() -> limiteur.verifier("alice"));
    }

    @Test
    void uneConnexionReussieRemetLesJetonsAZero() {
        rater("alice", 4);
        limiteur.reinitialiser("alice");

        rater("alice", 4);

        assertDoesNotThrow(() -> limiteur.verifier("alice"));
    }

    @Test
    void lesComptesSontIndependantsEtInsensiblesALaCasse() {
        rater("alice", 5);

        assertDoesNotThrow(() -> limiteur.verifier("bob"));
        assertThrows(TropDeTentativesException.class, () -> limiteur.verifier(" ALICE "));
    }
}
