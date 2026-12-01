package com.example.gestionprojets.dto.request;

import com.example.gestionprojets.enums.Priorite;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class TacheRequest {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 255, message = "Le titre ne doit pas dépasser 255 caractères")
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    private Priorite priorite;

    @NotNull(message = "La date limite est obligatoire")
    private LocalDate dateLimite;

    @NotNull(message = "Le projet est obligatoire")
    private Long projetId;

    private Long employeId;
}