package com.example.gestionprojets.controller;

import com.example.gestionprojets.dto.request.AffectationRequest;
import com.example.gestionprojets.dto.request.PrioriteRequest;
import com.example.gestionprojets.dto.request.StatutTacheRequest;
import com.example.gestionprojets.dto.request.TacheRequest;
import com.example.gestionprojets.dto.response.TacheResponse;
import com.example.gestionprojets.enums.Role;
import com.example.gestionprojets.security.CurrentUser;
import com.example.gestionprojets.service.TacheService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taches")
@RequiredArgsConstructor
public class TacheController {

    private final TacheService tacheService;
    private final CurrentUser currentUser;

    @PostMapping
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public ResponseEntity<TacheResponse> creer(@Valid @RequestBody TacheRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tacheService.creer(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CHEF_PROJET','ADMIN')")
    public List<TacheResponse> findAll() {
        return tacheService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CHEF_PROJET','EMPLOYE','ADMIN')")
    public TacheResponse findById(@PathVariable Long id) {
        return tacheService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public TacheResponse modifier(@PathVariable Long id, @Valid @RequestBody TacheRequest request) {
        return tacheService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        tacheService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('CHEF_PROJET','EMPLOYE')")
    public TacheResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutTacheRequest request) {
        var user = currentUser.get();
        boolean estChef = user.getRole() == Role.CHEF_PROJET;
        return tacheService.changerStatut(id, request.getStatut(), user.getId(), estChef);
    }

    @PatchMapping("/{id}/priorite")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public TacheResponse changerPriorite(@PathVariable Long id, @Valid @RequestBody PrioriteRequest request) {
        return tacheService.changerPriorite(id, request.getPriorite());
    }

    @PatchMapping("/{id}/affectation")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public TacheResponse affecter(@PathVariable Long id, @Valid @RequestBody AffectationRequest request) {
        return tacheService.affecter(id, request.getEmployeId());
    }

    @DeleteMapping("/{id}/affectation")
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public TacheResponse desaffecter(@PathVariable Long id) {
        return tacheService.desaffecter(id);
    }
}