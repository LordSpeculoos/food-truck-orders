package com.specu.food_truck_eater.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import com.specu.food_truck_eater.dto.AuthResponse;
import com.specu.food_truck_eater.dto.LoginRequest;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.security.JwtService;
import com.specu.food_truck_eater.security.LimiteurConnexions;
import com.specu.food_truck_eater.service.UserService;

// Login public (permitAll dans SecurityConfig) : vérifie le mot de passe, renvoie un jeton JWT
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final LimiteurConnexions limiteurConnexions;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserService userService,
                          LimiteurConnexions limiteurConnexions) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.limiteurConnexions = limiteurConnexions;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest requete) {
        // Lève TropDeTentativesException (429) si les 5 essais sont épuisés, avant même de tester le mot de passe
        limiteurConnexions.verifier(requete.username());
        try {
            // Lève AuthenticationException si le nom ou le mot de passe sont incorrects
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requete.username(), requete.motDePasse()));
        } catch (AuthenticationException e) {
            limiteurConnexions.enregistrerEchec(requete.username());
            throw e;
        }
        limiteurConnexions.reinitialiser(requete.username());

        User user = userService.getUserByUsername(requete.username()).orElseThrow();
        String jeton = jwtService.genererToken(user.getUsername(), user.getRole());
        return ResponseEntity.ok(new AuthResponse(jeton, "Bearer", user.getId(), user.getUsername(), user.getRole()));
    }

    // Identifiants incorrects : 401 sans détail sur ce qui est faux
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<String> identifiantsIncorrects(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Identifiants incorrects");
    }
}
