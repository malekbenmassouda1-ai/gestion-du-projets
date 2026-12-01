package com.example.gestionprojets.dto.request;

import com.example.gestionprojets.enums.Priorite;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PrioriteRequest {

    @NotNull(message = "La priorité est obligatoire")
    private Priorite priorite;
}