package com.example.gestionprojets.dto.response;

import com.example.gestionprojets.enums.StatutProjet;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvancementResponse {

    private Long projetId;
    private String projetNom;
    private StatutProjet statut;
    private long totalTaches;
    private long tachesTerminees;
    private long tachesEnCours;
    private long tachesNonCommencees;
    private double pourcentageAvancement;
}