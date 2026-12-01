package com.example.gestionprojets.repository;

import com.example.gestionprojets.entity.Projet;
import com.example.gestionprojets.enums.StatutProjet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjetRepository extends JpaRepository<Projet, Long> {

    boolean existsByNom(String nom);

    boolean existsByNomAndIdNot(String nom, Long id);

    List<Projet> findByChefProjetId(Long chefProjetId);

    // Projets où l'employé a au moins une tâche
    @Query("SELECT DISTINCT t.projet FROM Tache t WHERE t.employe.id = :employeId")
    List<Projet> findProjetsByEmployeId(@Param("employeId") Long employeId);

    long countByStatut(StatutProjet statut);
}