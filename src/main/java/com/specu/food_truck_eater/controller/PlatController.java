package com.specu.food_truck_eater.controller;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.service.PlatRequest;
import com.specu.food_truck_eater.service.PlatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// Les règles de rôle sont dans PlatService (@PreAuthorize)
@Tag(name = "Plats", description = "Gestion du menu du food truck")
@RestController
@RequestMapping("/api/plats")
public class PlatController {

    private final PlatService platService;

    public PlatController(PlatService platService) {
        this.platService = platService;
    }

    // Menu : tous les plats (les épuisés ont disponible=false), accessible à tout utilisateur connecté
    @Operation(summary = "Menu", description = "Liste tous les plats, y compris les épuisés (disponible=false). Accessible à tout utilisateur connecté.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des plats"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @GetMapping
    public List<Plat> getMenu() {
        return platService.getMenu();
    }

    // Vue de la cuisine : tous les plats, y compris les indisponibles
    @Operation(summary = "Tous les plats", description = "Liste tous les plats, y compris les indisponibles. Vue de la cuisine.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste complète des plats"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @GetMapping("/tous")
    public List<Plat> getTousLesPlats() {
        return platService.getTousLesPlats();
    }

    @Operation(summary = "Détail d'un plat", description = "Renvoie un plat par son identifiant.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Plat trouvé"),
        @ApiResponse(responseCode = "404", description = "Plat introuvable"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @GetMapping("/{id}")
    public Plat getPlat(@Parameter(description = "Identifiant du plat", example = "1") @PathVariable Long id) {
        return platService.getPlat(id);
    }

    @Operation(summary = "Créer un plat", description = "Réservé aux cuisiniers et aux administrateurs.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Plat créé"),
        @ApiResponse(responseCode = "400", description = "Nom ou prix invalide"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "403", description = "Rôle insuffisant")
    })
    @PostMapping
    public ResponseEntity<Plat> creerPlat(@Valid @RequestBody PlatRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(platService.creerPlat(requete));
    }

    @Operation(summary = "Modifier un plat", description = "Réservé aux cuisiniers et aux administrateurs.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Plat modifié"),
        @ApiResponse(responseCode = "400", description = "Nom ou prix invalide"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "403", description = "Rôle insuffisant"),
        @ApiResponse(responseCode = "404", description = "Plat introuvable")
    })
    @PutMapping("/{id}")
    public Plat modifierPlat(@Parameter(description = "Identifiant du plat", example = "1") @PathVariable Long id,
                             @Valid @RequestBody PlatRequest requete) {
        return platService.modifierPlat(id, requete);
    }

    // Retire le plat du menu sans le supprimer (les commandes passées le référencent)
    @Operation(summary = "Changer la disponibilité",
               description = "Met un plat en ligne ou hors menu sans le supprimer. Réservé aux cuisiniers et aux administrateurs.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Disponibilité mise à jour"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "403", description = "Rôle insuffisant"),
        @ApiResponse(responseCode = "404", description = "Plat introuvable")
    })
    @PatchMapping("/{id}/disponibilite")
    public Plat changerDisponibilite(@Parameter(description = "Identifiant du plat", example = "1") @PathVariable Long id,
                                     @Parameter(description = "true pour mettre au menu, false pour le retirer")
                                     @RequestParam boolean disponible) {
        return platService.changerDisponibilite(id, disponible);
    }
}
