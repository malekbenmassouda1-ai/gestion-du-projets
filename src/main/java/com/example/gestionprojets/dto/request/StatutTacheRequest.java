package com.example.gestionprojets.dto.request;

import com.example.gestionprojets.enums.StatutTache;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StatutTacheRequest {

    @NotNull(message = "Le statut est obligatoire")
    private StatutTache statut;
}