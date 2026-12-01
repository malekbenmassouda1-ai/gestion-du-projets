package com.example.gestionprojets.security;

import com.example.gestionprojets.entity.Utilisateur;
import com.example.gestionprojets.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UtilisateurRepository utilisateurRepository;

    public Utilisateur get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Utilisateur non authentifié"));
    }

    public Long id() {
        return get().getId();
    }
}