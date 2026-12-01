package com.example.gestionprojets.entity;

import com.example.gestionprojets.enums.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("EMPLOYE")
@Getter
@Setter
@NoArgsConstructor
public class Employe extends Utilisateur {

    @OneToMany(mappedBy = "employe")
    private List<Tache> taches = new ArrayList<>();

    @Override
    public Role getRole() {
        return Role.EMPLOYE;
    }
}