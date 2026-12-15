package com.specu.food_truck_eater.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.exception.RessourceIntrouvableException;
import com.specu.food_truck_eater.model.Plat;
import com.specu.food_truck_eater.repository.PlatRepository;

@Service
@Transactional
public class PlatService {

    private static final int NOM_MAX = 50;

    private final PlatRepository platRepository;

    public PlatService(PlatRepository platRepository) {
        this.platRepository = platRepository;
    }

    // Menu affiché aux clients : tous les plats, les épuisés sont signalés par le champ `disponible`
    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public List<Plat> getMenu() {
        return platRepository.findAll();
    }

    // Vue de la cuisine : tous les plats, y compris les indisponibles
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    @Transactional(readOnly = true)
    public List<Plat> getTousLesPlats() {
        return platRepository.findAll();
    }

    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public Plat getPlat(Long id) {
        return platRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Plat introuvable : " + id));
    }

    // Un nouveau plat est disponible par défaut
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    public Plat creerPlat(PlatRequest requete) {
        validerRequete(requete);
        Plat plat = Plat.builder()
                .nom(requete.nom())
                .description(requete.description())
                .prix(requete.prix())
                .build();
        return platRepository.save(plat);
    }

    // Ne modifie pas la disponibilité : passer par changerDisponibilite
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    public Plat modifierPlat(Long id, PlatRequest requete) {
        validerRequete(requete);
        Plat plat = getPlat(id);
        plat.setNom(requete.nom());
        plat.setDescription(requete.description());
        plat.setPrix(requete.prix());
        return platRepository.save(plat);
    }

    // Un plat n'est pas supprimé : il est retiré du menu, car les commandes passées le référencent
    @PreAuthorize("hasAnyRole('COOK','ADMIN')")
    public Plat changerDisponibilite(Long id, boolean disponible) {
        // Verrou : attend la fin d'une commande en cours sur ce plat
        Plat plat = platRepository.findByIdPourMiseAJour(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Plat introuvable : " + id));
        plat.setDisponible(disponible);
        return platRepository.save(plat);
    }

    // Mêmes règles que les contraintes de l'entité Plat (@NotBlank, @Size, @NotNull, @Positive)
    private void validerRequete(PlatRequest requete) {
        if (requete.nom() == null || requete.nom().isBlank()) {
            throw new OperationInvalideException("Le nom du plat est requis");
        }
        if (requete.nom().length() > NOM_MAX) {
            throw new OperationInvalideException("Le nom du plat doit contenir au plus " + NOM_MAX + " caractères");
        }
        if (requete.prix() == null || requete.prix().compareTo(BigDecimal.ZERO) <= 0) {
            throw new OperationInvalideException("Le prix doit être supérieur à 0");
        }
    }
}
