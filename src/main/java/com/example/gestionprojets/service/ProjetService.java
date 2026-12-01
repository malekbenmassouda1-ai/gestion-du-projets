package com.example.gestionprojets.service;

import com.example.gestionprojets.dto.request.ProjetRequest;
import com.example.gestionprojets.dto.response.AvancementResponse;
import com.example.gestionprojets.dto.response.ProjetResponse;

import java.util.List;

public interface ProjetService {

    ProjetResponse creer(ProjetRequest request, Long chefProjetId);

    List<ProjetResponse> findAll();

    List<ProjetResponse> findByChefProjet(Long chefProjetId);

    List<ProjetResponse> findByEmploye(Long employeId);

    ProjetResponse findById(Long id);

    ProjetResponse modifier(Long id, ProjetRequest request);

    void supprimer(Long id);

    AvancementResponse avancement(Long id);

    void recalculerStatut(Long projetId);
}