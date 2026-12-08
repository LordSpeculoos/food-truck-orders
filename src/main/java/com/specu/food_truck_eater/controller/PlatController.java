package com.specu.food_truck_eater.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.service.PlatRequest;
import com.specu.food_truck_eater.service.PlatService;

// Les règles de rôle sont dans PlatService (@PreAuthorize)
@RestController
@RequestMapping("/api/plats")
public class PlatController {

    private final PlatService platService;

    public PlatController(PlatService platService) {
        this.platService = platService;
    }

    // Menu : plats disponibles, accessible à tout utilisateur connecté
    @GetMapping
    public List<Plat> getMenu() {
        return platService.getMenu();
    }

    // Vue de la cuisine : tous les plats, y compris les indisponibles
    @GetMapping("/tous")
    public List<Plat> getTousLesPlats() {
        return platService.getTousLesPlats();
    }

    @GetMapping("/{id}")
    public Plat getPlat(@PathVariable Long id) {
        return platService.getPlat(id);
    }

    @PostMapping
    public ResponseEntity<Plat> creerPlat(@RequestBody PlatRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(platService.creerPlat(requete));
    }

    @PutMapping("/{id}")
    public Plat modifierPlat(@PathVariable Long id, @RequestBody PlatRequest requete) {
        return platService.modifierPlat(id, requete);
    }

    // Retire le plat du menu sans le supprimer (les commandes passées le référencent)
    @PatchMapping("/{id}/disponibilite")
    public Plat changerDisponibilite(@PathVariable Long id, @RequestParam boolean disponible) {
        return platService.changerDisponibilite(id, disponible);
    }
}
