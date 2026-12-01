package com.example.gestionprojets.controller;

import com.example.gestionprojets.dto.request.UtilisateurRequest;
import com.example.gestionprojets.dto.response.UtilisateurResponse;
import com.example.gestionprojets.entity.ChefProjet;
import com.example.gestionprojets.exception.DuplicateResourceException;
import com.example.gestionprojets.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/chefs")
    public ResponseEntity<UtilisateurResponse> creerChef(@Valid @RequestBody UtilisateurRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email déjà utilisé");
        }
        ChefProjet chef = new ChefProjet();
        chef.setNom(request.getNom());
        chef.setEmail(request.getEmail());
        chef.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        chef = utilisateurRepository.save(chef);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new UtilisateurResponse(chef.getId(), chef.getNom(), chef.getEmail(), chef.getRole().name()));
    }
}