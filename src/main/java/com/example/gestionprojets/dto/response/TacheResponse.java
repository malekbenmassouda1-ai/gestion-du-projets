package com.example.gestionprojets.dto.response;

import com.example.gestionprojets.enums.Priorite;
import com.example.gestionprojets.enums.StatutTache;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TacheResponse {

    private Long id;
    private String titre;
    private String description;
    private StatutTache statut;
    private Priorite priorite;
    private LocalDate dateLimite;
    private Long projetId;
    private String projetNom;
    private Long employeId;
    private String employeNom;
    private boolean enRetard;
}