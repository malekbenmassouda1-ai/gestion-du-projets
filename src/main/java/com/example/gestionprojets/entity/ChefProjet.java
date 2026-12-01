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
@DiscriminatorValue("CHEF_PROJET")
@Getter
@Setter
@NoArgsConstructor
public class ChefProjet extends Utilisateur {

    @OneToMany(mappedBy = "chefProjet")
    private List<Projet> projets = new ArrayList<>();

    @Override
    public Role getRole() {
        return Role.CHEF_PROJET;
    }
}