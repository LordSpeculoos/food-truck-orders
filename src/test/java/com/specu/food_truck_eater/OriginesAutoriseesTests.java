package com.specu.food_truck_eater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.specu.food_truck_eater.config.OriginesAutorisees;

class OriginesAutoriseesTests {

    @Test
    void sansIpSeulLocalhostEstAutorise() {
        assertEquals(java.util.List.of("http://localhost:5173"), new OriginesAutorisees("").origines());
    }

    @Test
    void ipsListeesSontAjouteesAvecLePortDuFront() {
        OriginesAutorisees origines = new OriginesAutorisees(" 192.168.1.15 , 10.0.0.5,");
        assertEquals(java.util.List.of(
                "http://localhost:5173",
                "http://192.168.1.15:5173",
                "http://10.0.0.5:5173"), origines.origines());
    }

    @Test
    void ipInvalideEstRefusee() {
        assertThrows(IllegalStateException.class, () -> new OriginesAutorisees("192.168.1.300"));
        assertThrows(IllegalStateException.class, () -> new OriginesAutorisees("http://192.168.1.15"));
        assertThrows(IllegalStateException.class, () -> new OriginesAutorisees("monpc.local"));
    }
}
