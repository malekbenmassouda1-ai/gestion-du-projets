package com.example.gestionprojets.controller;

import com.example.gestionprojets.dto.request.ProjetRequest;
import com.example.gestionprojets.dto.response.AvancementResponse;
import com.example.gestionprojets.dto.response.ProjetResponse;
import com.example.gestionprojets.security.CurrentUser;
import com.example.gestionprojets.service.ProjetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService projetService;
    private final CurrentUser currentUser;

    @PostMapping
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public ResponseEntity<ProjetResponse> creer(@Valid @RequestBody ProjetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projetService.creer(request, currentUser.id()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CHEF_PROJET','ADMIN')")
    public List<ProjetResponse> findAll() {
        return projetService.findAll();
    }

    // Mes projets (chef connecté)
    @GetMapping("/mes-projets")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public List<ProjetResponse> mesProjets() {
        return projetService.findByChefProjet(currentUser.id());
    }

    // Projets où je suis affecté (employé connecté)
    @GetMapping("/mes-affectations")
    @PreAuthorize("hasRole('EMPLOYE')")
    public List<ProjetResponse> mesAffectations() {
        return projetService.findByEmploye(currentUser.id());
    }

    @GetMapping("/{id}")
    public ProjetResponse findById(@PathVariable Long id) {
        return projetService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public ProjetResponse modifier(@PathVariable Long id, @Valid @RequestBody ProjetRequest request) {
        return projetService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        projetService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/avancement")
    public AvancementResponse avancement(@PathVariable Long id) {
        return projetService.avancement(id);
    }
}