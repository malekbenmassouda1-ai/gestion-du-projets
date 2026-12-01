package com.example.gestionprojets.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UtilisateurRequest {
    @NotBlank
    private String nom;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String motDePasse;
}