package com.specu.food_truck_eater.service;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.exception.OperationInvalideException;
import com.specu.food_truck_eater.model.Role;
import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private static final int USERNAME_MIN = 3;
    private static final int USERNAME_MAX = 50;
    private static final int MOT_DE_PASSE_MIN = 8;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Inscription publique : le rôle est toujours CLIENT
    public User registerUser(String username, String motDePasse) {
        return creerCompte(username, motDePasse, Role.CLIENT);
    }

    // Création de compte avec un rôle donné : réservée au code serveur (bootstrap admin, futurs endpoints ADMIN)
    public User creerCompte(String username, String motDePasse, Role role) {
        if (username == null || username.isBlank()) {
            throw new OperationInvalideException("Le nom d'utilisateur est requis");
        }
        if (username.length() < USERNAME_MIN || username.length() > USERNAME_MAX) {
            throw new OperationInvalideException("Le nom d'utilisateur doit contenir entre "
                    + USERNAME_MIN + " et " + USERNAME_MAX + " caractères");
        }
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new OperationInvalideException("Le mot de passe doit contenir au moins "
                    + MOT_DE_PASSE_MIN + " caractères");
        }
        if (userRepository.existsByUsername(username)) {
            throw new OperationInvalideException("Ce nom d'utilisateur est déjà pris");
        }

        User user = User.builder()
                .username(username)
                .motDePasse(passwordEncoder.encode(motDePasse))
                .role(role)
                .build();
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Deux inscriptions simultanées du même nom : la contrainte d'unicité en base tranche
            throw new OperationInvalideException("Ce nom d'utilisateur est déjà pris");
        }
    }
}
