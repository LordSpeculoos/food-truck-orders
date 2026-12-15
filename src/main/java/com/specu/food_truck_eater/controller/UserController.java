package com.specu.food_truck_eater.controller;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.specu.food_truck_eater.dto.InscriptionRequest;
import com.specu.food_truck_eater.dto.UserResponse;
import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream().map(UserResponse::depuis).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(UserResponse::depuis)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/by-username/{username}")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        return userService.getUserByUsername(username)
                .map(UserResponse::depuis)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody InscriptionRequest requete) {
        UserResponse cree = UserResponse.depuis(userService.registerUser(requete.username(), requete.motDePasse()));
        return ResponseEntity.ok(cree);
    }

    // Erreurs métier (nom déjà pris, mot de passe trop court...) renvoyées en 400 avec le message
    @ExceptionHandler(OperationInvalideException.class)
    public ResponseEntity<String> erreurMetier(OperationInvalideException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
