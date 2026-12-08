package com.specu.food_truck_eater;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.security.JwtAuthenticationFilter;
import com.specu.food_truck_eater.security.JwtService;

// Test unitaire du filtre : requête simulée, chaîne de filtres factice.
class JwtAuthenticationFilterTests {

    private final JwtService jwtService = new JwtService("secret-de-test-au-moins-trente-deux-octets", 60);
    private final JwtAuthenticationFilter filtre = new JwtAuthenticationFilter(jwtService);

    @AfterEach
    void nettoyerLeContexte() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void jetonValide_authentifieAvecLeRole() throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest();
        requete.addHeader("Authorization", "Bearer " + jwtService.genererToken("chef", Role.COOK));
        MockFilterChain chaine = new MockFilterChain();

        filtre.doFilter(requete, new MockHttpServletResponse(), chaine);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertThat(auth).isNotNull();
        assertThat(auth.getName()).isEqualTo("chef");
        assertThat(auth.getAuthorities()).extracting("authority").containsExactly("ROLE_COOK");
        assertThat(chaine.getRequest()).isSameAs(requete);
    }

    @Test
    void sansEnTeteAuthorization_nAuthentifiePas() throws Exception {
        MockFilterChain chaine = new MockFilterChain();

        filtre.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), chaine);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chaine.getRequest()).isNotNull();
    }

    @Test
    void jetonInvalide_nAuthentifiePasMaisContinueLaChaine() throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest();
        requete.addHeader("Authorization", "Bearer n-importe-quoi");
        MockFilterChain chaine = new MockFilterChain();

        filtre.doFilter(requete, new MockHttpServletResponse(), chaine);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chaine.getRequest()).isSameAs(requete);
    }
}
