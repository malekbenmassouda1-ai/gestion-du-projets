package com.example.gestionprojets.repository;

import com.example.gestionprojets.entity.Tache;
import com.example.gestionprojets.enums.Priorite;
import com.example.gestionprojets.enums.StatutTache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TacheRepository extends JpaRepository<Tache, Long>, JpaSpecificationExecutor<Tache> {

    boolean existsByProjetId(Long projetId);

    long countByProjetId(Long projetId);

    long countByProjetIdAndStatut(Long projetId, StatutTache statut);

    List<Tache> findByProjetId(Long projetId);

    List<Tache> findByEmployeId(Long employeId);

    List<Tache> findByProjetChefProjetId(Long chefProjetId);

    boolean existsByEmployeIdAndStatut(Long employeId, StatutTache statut);

    long countByStatut(StatutTache statut);

    @Query("SELECT COUNT(t) FROM Tache t WHERE t.dateLimite < :date AND t.statut <> :statut")
    long countEnRetard(@Param("date") LocalDate date, @Param("statut") StatutTache statut);
}