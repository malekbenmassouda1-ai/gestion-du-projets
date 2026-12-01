package com.example.gestionprojets.mapper;

import com.example.gestionprojets.dto.response.TacheResponse;
import com.example.gestionprojets.entity.Tache;
import com.example.gestionprojets.enums.StatutTache;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TacheMapper {

    public TacheResponse toResponse(Tache tache) {
        boolean enRetard = tache.getStatut() != StatutTache.TERMINEE
                && tache.getDateLimite().isBefore(LocalDate.now());

        return new TacheResponse(
                tache.getId(),
                tache.getTitre(),
                tache.getDescription(),
                tache.getStatut(),
                tache.getPriorite(),
                tache.getDateLimite(),
                tache.getProjet().getId(),
                tache.getProjet().getNom(),
                tache.getEmploye() != null ? tache.getEmploye().getId() : null,
                tache.getEmploye() != null ? tache.getEmploye().getNom() : null,
                enRetard
        );
    }
}