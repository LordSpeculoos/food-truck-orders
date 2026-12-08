package com.specu.food_truck_eater.controller;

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
import com.specu.food_truck_eater.service.UserService;

// Login public (permitAll dans SecurityConfig) : vérifie le mot de passe, renvoie un jeton JWT
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest requete) {
        // Lève AuthenticationException si le nom ou le mot de passe sont incorrects
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(requete.username(), requete.motDePasse()));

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
