package com.example.gestionprojets.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private long totalProjets;
    private long totalTaches;
    private long tachesTerminees;
    private long tachesEnCours;
    private long tachesNonCommencees;
    private long tachesEnRetard;
    private long projetsTermines;
}