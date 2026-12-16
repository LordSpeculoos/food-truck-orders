package com.specu.food_truck_eater.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.dto.CommandeResponse;
import com.specu.food_truck_eater.event.StatutCommandeChange;
import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.exception.RessourceIntrouvableException;
import com.specu.food_truck_eater.model.Commande;
import com.specu.food_truck_eater.model.LigneCommande;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.model.StatutCommande;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.CommandeRepository;
import com.specu.food_truck_eater.repository.PlatRepository;
import com.specu.food_truck_eater.repository.UserRepository;

@Service
@Transactional
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final UserRepository userRepository;
    private final PlatRepository platRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CommandeService(CommandeRepository commandeRepository,
                           UserRepository userRepository,
                           PlatRepository platRepository,
                           ApplicationEventPublisher eventPublisher) {
        this.commandeRepository = commandeRepository;
        this.userRepository = userRepository;
        this.platRepository = platRepository;
        this.eventPublisher = eventPublisher;
    }

    // Une même commande ne peut pas contenir deux lignes pour le même plat : les quantités sont fusionnées
    // Un client ne commande que pour son propre compte ; l'admin peut commander pour n'importe qui
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CLIENT') and @securite.estSoiMeme(authentication, #userId))")
    public Commande passerCommande(Long userId, List<LigneCommandeRequest> lignes) {
        if (lignes == null || lignes.isEmpty()) {
            throw new OperationInvalideException("La commande doit contenir au moins un plat");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + userId));

        // Ids triés : les verrous sont toujours pris dans le même ordre (pas d'interblocage entre deux commandes)
        Map<Long, Integer> quantitesParPlat = new TreeMap<>();
        for (LigneCommandeRequest ligne : lignes) {
            if (ligne.quantite() <= 0) {
                throw new OperationInvalideException("La quantité doit être supérieure à 0");
            }
            quantitesParPlat.merge(ligne.platId(), ligne.quantite(), Integer::sum);
        }

        Commande commande = Commande.builder().user(user).statut(StatutCommande.EN_ATTENTE).build();
        for (Map.Entry<Long, Integer> entree : quantitesParPlat.entrySet()) {
            // Verrou en écriture : la disponibilité ne peut pas changer avant la fin de la transaction
            Plat plat = platRepository.findByIdPourMiseAJour(entree.getKey())
                    .orElseThrow(() -> new RessourceIntrouvableException("Plat introuvable : " + entree.getKey()));
            if (!plat.isDisponible()) {
                throw new OperationInvalideException("Veuillez nous excuser, le(s) plat(s) suivant(s) n'est plus disponible : " + plat.getNom());
            }
            // Prix figé au moment de la commande
            commande.ajouterLigne(LigneCommande.builder()
                    .plat(plat)
                    .quantite(entree.getValue())
                    .prixUnitaire(plat.getPrix())
                    .build());
        }

        Commande enregistree = commandeRepository.save(commande);
        // La cuisine voit arriver la nouvelle commande (EN_ATTENTE) en direct, après le commit
        eventPublisher.publishEvent(new StatutCommandeChange(CommandeResponse.depuis(enregistree)));
        return enregistree;
    }

    // Cuisine et admin voient toutes les commandes ; un client seulement les siennes
    @PreAuthorize("hasAnyRole('COOK','ADMIN') or (hasRole('CLIENT') and @securite.estProprietaireCommande(authentication, #id))")
    @Transactional(readOnly = true)
    public Commande getCommande(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable : " + id));
    }

    // File de la cuisine : commandes à traiter, les plus anciennes d'abord
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    @Transactional(readOnly = true)
    public List<Commande> getFileCuisine() {
        return commandeRepository.findByStatutInOrderByHeureDePassationAsc(
                List.of(StatutCommande.EN_ATTENTE, StatutCommande.EN_PREPARATION));
    }

    // Commandes d'un statut donné, les plus anciennes d'abord
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    @Transactional(readOnly = true)
    public List<Commande> getCommandesParStatut(StatutCommande statut) {
        return commandeRepository.findByStatutOrderByHeureDePassationAsc(statut);
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('CLIENT') and @securite.estSoiMeme(authentication, #userId))")
    @Transactional(readOnly = true)
    public List<Commande> getHistorique(Long userId) {
        return commandeRepository.findByUserIdOrderByHeureDePassationDesc(userId);
    }

    // La cuisine fait avancer d'un cran à la fois ; l'admin peut fixer n'importe quel statut
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    public Commande changerStatut(Long id, StatutCommande nouveau) {
        return appliquerStatut(getCommande(id), nouveau, estAdmin());
    }

    // Route dédiée au client : seul le propriétaire confirme la réception (PRETE -> LIVREE), et rien d'autre
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CLIENT') and @securite.estProprietaireCommande(authentication, #id))")
    public Commande validerLivraison(Long id) {
        return appliquerStatut(getCommande(id), StatutCommande.LIVREE, estAdmin());
    }

    private Commande appliquerStatut(Commande commande, StatutCommande nouveau, boolean contournerRegles) {
        if (!contournerRegles && !commande.getStatut().peutPasserA(nouveau)) {
            throw new OperationInvalideException(
                    "Transition interdite : " + commande.getStatut() + " -> " + nouveau);
        }
        commande.setStatut(nouveau);
        Commande enregistree = commandeRepository.save(commande);
        eventPublisher.publishEvent(new StatutCommandeChange(CommandeResponse.depuis(enregistree)));
        return enregistree;
    }

    private boolean estAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
