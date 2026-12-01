package com.example.gestionprojets.dto.response;

import com.example.gestionprojets.enums.StatutProjet;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjetResponse {

    private Long id;
    private String nom;
    private String description;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutProjet statut;
    private Long chefProjetId;
    private String chefProjetNom;
    private long nombreTaches;
}