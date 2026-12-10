package com.specu.food_truck_eater;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.security.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

// Test unitaire : JwtService est instancié directement, sans Spring.
class JwtServiceTests {

    private static final String SECRET = "secret-de-test-au-moins-trente-deux-octets";

    private final JwtService service = new JwtService(SECRET, 60);

    @Test
    void genererToken_contientLeSujetEtLeRole() {
        Claims claims = service.lireClaims(service.genererToken("chef", Role.COOK));

        assertThat(claims.getSubject()).isEqualTo("chef");
        assertThat(claims.get("role", String.class)).isEqualTo("COOK");
    }

    @Test
    void lireClaims_refuseUnJetonFalsifie() {
        String valide = service.genererToken("chef", Role.ADMIN);
        int debut = valide.lastIndexOf('.') + 1;
        int milieu = debut + (valide.length() - debut) / 2;
        char remplacant = valide.charAt(milieu) == 'A' ? 'B' : 'A';
        String falsifie = valide.substring(0, milieu) + remplacant + valide.substring(milieu + 1);

        assertThrows(JwtException.class, () -> service.lireClaims(falsifie));
    }

    @Test
    void lireClaims_refuseUnJetonSigneAvecUneAutreCle() {
        JwtService autre = new JwtService("une-autre-cle-tres-differente-de-la-premiere", 60);

        assertThrows(JwtException.class, () -> service.lireClaims(autre.genererToken("intrus", Role.ADMIN)));
    }

    @Test
    void lireClaims_refuseUnJetonExpire() {
        JwtService expire = new JwtService(SECRET, -1);

        assertThrows(JwtException.class, () -> service.lireClaims(expire.genererToken("chef", Role.COOK)));
    }

    @Test
    void constructeur_refuseUnSecretTropCourt() {
        assertThrows(IllegalStateException.class, () -> new JwtService("trop-court", 60));
    }

    @Test
    void sansSecret_surH2_unCleAleatoireEstGeneree() {
        JwtService sansCle = new JwtService("", 60, "jdbc:h2:mem:test");

        String jeton = sansCle.genererToken("chef", Role.COOK);

        assertEquals("chef", sansCle.lireClaims(jeton).getSubject());
    }

    @Test
    void sansSecret_horsH2_estRefuse() {
        assertThrows(IllegalStateException.class, () -> new JwtService("", 60, "jdbc:mysql://localhost:3306/x"));
    }
}
