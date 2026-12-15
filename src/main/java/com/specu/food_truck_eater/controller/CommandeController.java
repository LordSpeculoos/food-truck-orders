package com.specu.food_truck_eater.controller;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.specu.food_truck_eater.dto.CommandeRequest;
import com.specu.food_truck_eater.dto.CommandeResponse;
import com.specu.food_truck_eater.dto.StatutRequest;
import com.specu.food_truck_eater.model.StatutCommande;
import com.specu.food_truck_eater.service.CommandeService;

// Les règles de rôle et de propriété sont dans CommandeService (@PreAuthorize)
@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    // Passer une commande (client pour lui-même, admin pour n'importe qui)
    @PostMapping
    public ResponseEntity<CommandeResponse> passerCommande(@Valid @RequestBody CommandeRequest requete) {
        CommandeResponse cree = CommandeResponse.depuis(
                commandeService.passerCommande(requete.userId(), requete.lignes()));
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping("/{id}")
    public CommandeResponse getCommande(@PathVariable Long id) {
        return CommandeResponse.depuis(commandeService.getCommande(id));
    }

    // File de la cuisine : commandes EN_ATTENTE ou EN_PREPARATION, les plus anciennes d'abord
    @GetMapping("/file-cuisine")
    public List<CommandeResponse> getFileCuisine() {
        return commandeService.getFileCuisine().stream().map(CommandeResponse::depuis).toList();
    }

    // Commandes d'un seul statut (EN_ATTENTE, EN_PREPARATION, PRETE ou LIVREE), les plus anciennes d'abord
    // Le client confirme la réception de sa commande : seule transition qu'il peut faire (PRETE -> LIVREE)
    @PatchMapping("/{id}/livraison")
    public CommandeResponse validerLivraison(@PathVariable Long id) {
        return CommandeResponse.depuis(commandeService.validerLivraison(id));
    }

    @GetMapping("/statut/{statut}")
    public List<CommandeResponse> getCommandesParStatut(@PathVariable StatutCommande statut) {
        return commandeService.getCommandesParStatut(statut).stream().map(CommandeResponse::depuis).toList();
    }

    @GetMapping("/utilisateurs/{userId}")
    public List<CommandeResponse> getHistorique(@PathVariable Long userId) {
        return commandeService.getHistorique(userId).stream().map(CommandeResponse::depuis).toList();
    }

    // Fait avancer la commande : EN_ATTENTE -> EN_PREPARATION -> PRETE -> LIVREE
    @PatchMapping("/{id}/statut")
    public CommandeResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest requete) {
        return CommandeResponse.depuis(commandeService.changerStatut(id, requete.statut()));
    }
}
