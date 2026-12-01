package com.example.gestionprojets.entity;

import com.example.gestionprojets.enums.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("ADMIN")
@NoArgsConstructor
public class Administrateur extends Utilisateur {

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}