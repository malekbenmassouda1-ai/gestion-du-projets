package com.example.gestionprojets.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AffectationRequest {

    @NotNull(message = "L'employé est obligatoire")
    private Long employeId;
}