package com.specu.food_truck_eater.service;

import java.util.Objects;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.specu.food_truck_eater.model.User;
import com.specu.food_truck_eater.repository.UserRepository;

// Relie la table users à Spring Security : l'authentification HTTP Basic passe par ce service.
// Le rôle de l'entité (CLIENT, COOK, ADMIN) devient l'autorité ROLE_<rôle>, utilisée par hasRole(...).
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public UtilisateurDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(Objects.requireNonNullElse(user.getMotDePasse(), ""))
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                .build();
    }
}
