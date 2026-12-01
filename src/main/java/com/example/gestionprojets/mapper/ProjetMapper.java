package com.example.gestionprojets.mapper;

import com.example.gestionprojets.dto.response.ProjetResponse;
import com.example.gestionprojets.entity.Projet;
import org.springframework.stereotype.Component;

@Component
public class ProjetMapper {

    public ProjetResponse toResponse(Projet projet, long nombreTaches) {
        return new ProjetResponse(
                projet.getId(),
                projet.getNom(),
                projet.getDescription(),
                projet.getDateDebut(),
                projet.getDateFin(),
                projet.getStatut(),
                projet.getChefProjet() != null ? projet.getChefProjet().getId() : null,
                projet.getChefProjet() != null ? projet.getChefProjet().getNom() : null,
                nombreTaches
        );
    }
}