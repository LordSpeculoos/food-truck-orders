package com.specu.food_truck_eater.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.specu.food_truck_eater.dto.ErreurReponse;

// Erreurs communes à tous les contrôleurs, toutes renvoyées au format ErreurReponse
@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireErreurs.class);

    private static ResponseEntity<ErreurReponse> reponse(HttpStatus statut, String code, String message) {
        return ResponseEntity.status(statut).body(ErreurReponse.de(statut.value(), code, message));
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurReponse> ressourceIntrouvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE", e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurReponse> routeInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "ROUTE_INCONNUE", "Route introuvable");
    }

    // 429 avec Retry-After (en secondes) : trop de connexions ratées
    @ExceptionHandler(TropDeTentativesException.class)
    public ResponseEntity<ErreurReponse> tropDeTentatives(TropDeTentativesException e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getSecondesRestantes()))
                .body(ErreurReponse.de(429, "TROP_DE_TENTATIVES", e.getMessage()));
    }

    @ExceptionHandler(OperationInvalideException.class)
    public ResponseEntity<ErreurReponse> operationInvalide(OperationInvalideException e) {
        return reponse(HttpStatus.BAD_REQUEST, "OPERATION_INVALIDE", e.getMessage());
    }

    // Corps JSON invalide (@Valid) : 400 avec la liste champ -> message
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> donneesInvalides(MethodArgumentNotValidException e) {
        Map<String, String> details = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> details.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(new ErreurReponse(400, "DONNEES_INVALIDES", "Données invalides", details));
    }

    // JSON malformé, corps absent, valeur d'enum inconnue...
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurReponse> corpsIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "CORPS_ILLISIBLE", "Corps de requête illisible ou invalide");
    }

    // Identifiant non numérique, statut inconnu dans l'URL...
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurReponse> parametreInvalide(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE", "Valeur invalide pour : " + e.getName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErreurReponse> methodeNonSupportee(HttpRequestMethodNotSupportedException e) {
        return reponse(HttpStatus.METHOD_NOT_ALLOWED, "METHODE_NON_SUPPORTEE", "Méthode HTTP non supportée");
    }

    // Identifiants incorrects : 401 sans détail sur ce qui est faux
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErreurReponse> nonAuthentifie(AuthenticationException e) {
        return reponse(HttpStatus.UNAUTHORIZED, "NON_AUTHENTIFIE", "Identifiants incorrects");
    }

    // Levée par les @PreAuthorize des services
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurReponse> accesRefuse(AccessDeniedException e) {
        return reponse(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé");
    }

    // Contrainte de base violée (ex. unicité) : message générique, jamais le détail SQL
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> conflitDonnees(DataIntegrityViolationException e) {
        LOG.warn("Violation de contrainte en base", e);
        return reponse(HttpStatus.CONFLICT, "CONFLIT", "La requête est en conflit avec l'état actuel des données");
    }

    // Repli : jamais de détail interne vers le client, tout est journalisé
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurReponse> erreurInterne(Exception e) {
        LOG.error("Erreur interne non gérée", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "ERREUR_INTERNE", "Erreur interne du serveur");
    }
}
