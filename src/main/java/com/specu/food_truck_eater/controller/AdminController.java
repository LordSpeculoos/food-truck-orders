package com.specu.food_truck_eater.controller;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.specu.food_truck_eater.dto.InscriptionRequest;
import com.specu.food_truck_eater.dto.UserResponse;
import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.service.UserService;

// Endpoints réservés aux ADMIN (règle "/api/admin/**" dans SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    // Crée un compte cuisinier : le rôle COOK est fixé ici, jamais lu dans la requête
    @PostMapping("/cuisiniers")
    public ResponseEntity<UserResponse> creerCuisinier(@Valid @RequestBody InscriptionRequest requete) {
        UserResponse cree = UserResponse.depuis(
                userService.creerCompte(requete.username(), requete.motDePasse(), Role.COOK));
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping("/cuisiniers")
    public List<UserResponse> listerCuisiniers() {
        return userService.getAllUsers().stream()
                .filter(u -> u.getRole() == Role.COOK)
                .map(UserResponse::depuis)
                .toList();
    }

    // Erreurs métier (nom déjà pris, mot de passe trop court...) renvoyées en 400 avec le message
    @ExceptionHandler(OperationInvalideException.class)
    public ResponseEntity<String> erreurMetier(OperationInvalideException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
