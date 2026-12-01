package com.example.gestionprojets.service.impl;

import com.example.gestionprojets.dto.request.TacheRequest;
import com.example.gestionprojets.dto.response.TacheResponse;
import com.example.gestionprojets.entity.Employe;
import com.example.gestionprojets.entity.Projet;
import com.example.gestionprojets.entity.Tache;
import com.example.gestionprojets.enums.Priorite;
import com.example.gestionprojets.enums.StatutTache;
import com.example.gestionprojets.exception.BusinessRuleException;
import com.example.gestionprojets.exception.ResourceNotFoundException;
import com.example.gestionprojets.mapper.TacheMapper;
import com.example.gestionprojets.repository.EmployeRepository;
import com.example.gestionprojets.repository.ProjetRepository;
import com.example.gestionprojets.repository.TacheRepository;
import com.example.gestionprojets.service.ProjetService;
import com.example.gestionprojets.service.TacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TacheServiceImpl implements TacheService {

    private final TacheRepository tacheRepository;
    private final ProjetRepository projetRepository;
    private final EmployeRepository employeRepository;
    private final ProjetService projetService;
    private final TacheMapper tacheMapper;

    @Override
    public TacheResponse creer(TacheRequest request) {
        // 1. vérifier l'existence du projet
        Projet projet = getProjet(request.getProjetId());

        // 2. vérifier l'employé (si affecté)
        Employe employe = request.getEmployeId() != null ? getEmploye(request.getEmployeId()) : null;

        // 3. vérifier la cohérence des dates
        verifierDateLimite(request, projet);

        // 4. INSERT
        Tache tache = new Tache();
        tache.setTitre(request.getTitre());
        tache.setDescription(request.getDescription());
        tache.setStatut(StatutTache.NON_COMMENCEE);
        tache.setPriorite(request.getPriorite() != null ? request.getPriorite() : Priorite.MOYENNE);
        tache.setDateLimite(request.getDateLimite());
        tache.setProjet(projet);
        tache.setEmploye(employe);
        tache = tacheRepository.save(tache);

        projetService.recalculerStatut(projet.getId());
        return tacheMapper.toResponse(tache);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TacheResponse> findAll() {
        return tacheRepository.findAll().stream().map(tacheMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TacheResponse findById(Long id) {
        return tacheMapper.toResponse(getTache(id));
    }

    @Override
    public TacheResponse modifier(Long id, TacheRequest request) {
        Tache tache = getTache(id);
        Long ancienProjetId = tache.getProjet().getId();

        Projet projet = getProjet(request.getProjetId());
        Employe employe = request.getEmployeId() != null ? getEmploye(request.getEmployeId()) : null;
        verifierDateLimite(request, projet);

        tache.setTitre(request.getTitre());
        tache.setDescription(request.getDescription());
        if (request.getPriorite() != null) {
            tache.setPriorite(request.getPriorite());
        }
        tache.setDateLimite(request.getDateLimite());
        tache.setProjet(projet);
        tache.setEmploye(employe);
        tache = tacheRepository.save(tache);

        projetService.recalculerStatut(projet.getId());
        if (!ancienProjetId.equals(projet.getId())) {
            projetService.recalculerStatut(ancienProjetId);
        }
        return tacheMapper.toResponse(tache);
    }

    @Override
    public void supprimer(Long id) {
        Tache tache = getTache(id);
        Long projetId = tache.getProjet().getId();
        tacheRepository.delete(tache);
        tacheRepository.flush();
        projetService.recalculerStatut(projetId);
    }

    @Override
    public TacheResponse changerStatut(Long id, StatutTache statut, Long utilisateurId, boolean estChef) {
        Tache tache = getTache(id);

        // un employé ne modifie que ses propres tâches
        if (!estChef && (tache.getEmploye() == null
                || !tache.getEmploye().getId().equals(utilisateurId))) {
            throw new AccessDeniedException("Vous ne pouvez modifier que vos propres tâches");
        }

        tache.setStatut(statut);
        tache = tacheRepository.save(tache);
        projetService.recalculerStatut(tache.getProjet().getId());
        return tacheMapper.toResponse(tache);
    }

    @Override
    public TacheResponse changerPriorite(Long id, Priorite priorite) {
        Tache tache = getTache(id);
        tache.setPriorite(priorite);
        return tacheMapper.toResponse(tacheRepository.save(tache));
    }

    @Override
    public TacheResponse affecter(Long id, Long employeId) {
        Tache tache = getTache(id);
        tache.setEmploye(getEmploye(employeId));
        return tacheMapper.toResponse(tacheRepository.save(tache));
    }

    @Override
    public TacheResponse desaffecter(Long id) {
        Tache tache = getTache(id);
        tache.setEmploye(null);
        return tacheMapper.toResponse(tacheRepository.save(tache));
    }

    // ---------- méthodes privées ----------

    private Tache getTache(Long id) {
        return tacheRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche introuvable"));
    }

    private Projet getProjet(Long id) {
        return projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable"));
    }

    private Employe getEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable"));
    }

    private void verifierDateLimite(TacheRequest request, Projet projet) {
        if (request.getDateLimite().isBefore(projet.getDateDebut())
                || request.getDateLimite().isAfter(projet.getDateFin())) {
            throw new BusinessRuleException("Date limite invalide : elle doit être comprise entre le "
                    + projet.getDateDebut() + " et le " + projet.getDateFin());
        }
    }
}