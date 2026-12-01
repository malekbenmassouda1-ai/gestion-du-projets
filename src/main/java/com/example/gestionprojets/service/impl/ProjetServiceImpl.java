package com.example.gestionprojets.service.impl;

import com.example.gestionprojets.dto.request.ProjetRequest;
import com.example.gestionprojets.dto.response.AvancementResponse;
import com.example.gestionprojets.dto.response.ProjetResponse;
import com.example.gestionprojets.entity.ChefProjet;
import com.example.gestionprojets.entity.Projet;
import com.example.gestionprojets.entity.Tache;
import com.example.gestionprojets.enums.StatutProjet;
import com.example.gestionprojets.enums.StatutTache;
import com.example.gestionprojets.exception.BusinessRuleException;
import com.example.gestionprojets.exception.DuplicateResourceException;
import com.example.gestionprojets.exception.ResourceNotFoundException;
import com.example.gestionprojets.mapper.ProjetMapper;
import com.example.gestionprojets.repository.ChefProjetRepository;
import com.example.gestionprojets.repository.ProjetRepository;
import com.example.gestionprojets.repository.TacheRepository;
import com.example.gestionprojets.service.ProjetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjetServiceImpl implements ProjetService {

    private final ProjetRepository projetRepository;
    private final TacheRepository tacheRepository;
    private final ChefProjetRepository chefProjetRepository;
    private final ProjetMapper projetMapper;

    @Override
    public ProjetResponse creer(ProjetRequest request, Long chefProjetId) {
        if (projetRepository.existsByNom(request.getNom())) {
            throw new DuplicateResourceException("Nom de projet déjà utilisé");
        }
        verifierDates(request);

        ChefProjet chef = chefProjetRepository.findById(chefProjetId)
                .orElseThrow(() -> new ResourceNotFoundException("Chef de projet introuvable"));

        Projet projet = new Projet();
        projet.setNom(request.getNom());
        projet.setDescription(request.getDescription());
        projet.setDateDebut(request.getDateDebut());
        projet.setDateFin(request.getDateFin());
        projet.setStatut(StatutProjet.NON_COMMENCE);
        projet.setChefProjet(chef);

        return toResponse(projetRepository.save(projet));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetResponse> findAll() {
        return projetRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetResponse> findByChefProjet(Long chefProjetId) {
        return projetRepository.findByChefProjetId(chefProjetId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetResponse> findByEmploye(Long employeId) {
        return projetRepository.findProjetsByEmployeId(employeId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetResponse findById(Long id) {
        return toResponse(getProjet(id));
    }

    @Override
    public ProjetResponse modifier(Long id, ProjetRequest request) {
        Projet projet = getProjet(id);

        if (projetRepository.existsByNomAndIdNot(request.getNom(), id)) {
            throw new DuplicateResourceException("Nom de projet déjà utilisé");
        }
        verifierDates(request);

        // Les tâches existantes doivent rester dans les nouvelles dates du projet
        List<Tache> taches = tacheRepository.findByProjetId(id);
        for (Tache t : taches) {
            if (t.getDateLimite().isBefore(request.getDateDebut())
                    || t.getDateLimite().isAfter(request.getDateFin())) {
                throw new BusinessRuleException(
                        "Impossible de modifier les dates : la tâche '" + t.getTitre()
                                + "' a une date limite en dehors des nouvelles dates du projet");
            }
        }

        projet.setNom(request.getNom());
        projet.setDescription(request.getDescription());
        projet.setDateDebut(request.getDateDebut());
        projet.setDateFin(request.getDateFin());

        return toResponse(projetRepository.save(projet));
    }

    @Override
    public void supprimer(Long id) {
        Projet projet = getProjet(id);
        if (tacheRepository.existsByProjetId(id)) {
            throw new BusinessRuleException("Impossible de supprimer un projet qui contient des tâches");
        }
        projetRepository.delete(projet);
    }

    @Override
    @Transactional(readOnly = true)
    public AvancementResponse avancement(Long id) {
        Projet projet = getProjet(id);
        long total = tacheRepository.countByProjetId(id);
        long terminees = tacheRepository.countByProjetIdAndStatut(id, StatutTache.TERMINEE);
        long enCours = tacheRepository.countByProjetIdAndStatut(id, StatutTache.EN_COURS);
        long nonCommencees = tacheRepository.countByProjetIdAndStatut(id, StatutTache.NON_COMMENCEE);
        double pourcentage = total == 0 ? 0.0 : Math.round(terminees * 1000.0 / total) / 10.0;

        return new AvancementResponse(projet.getId(), projet.getNom(), projet.getStatut(),
                total, terminees, enCours, nonCommencees, pourcentage);
    }

    /**
     * Règles de calcul du statut (points C du cahier) :
     * - aucune tâche                          -> NON_COMMENCE
     * - toutes les tâches terminées           -> TERMINE
     * - au moins une EN_COURS ou TERMINEE     -> EN_COURS
     * - sinon (toutes non commencées)         -> NON_COMMENCE
     */
    @Override
    public void recalculerStatut(Long projetId) {
        Projet projet = getProjet(projetId);

        long total = tacheRepository.countByProjetId(projetId);
        long terminees = tacheRepository.countByProjetIdAndStatut(projetId, StatutTache.TERMINEE);
        long enCours = tacheRepository.countByProjetIdAndStatut(projetId, StatutTache.EN_COURS);

        StatutProjet nouveau;
        if (total == 0) {
            nouveau = StatutProjet.NON_COMMENCE;
        } else if (terminees == total) {
            nouveau = StatutProjet.TERMINE;
        } else if (enCours > 0 || terminees > 0) {
            nouveau = StatutProjet.EN_COURS;
        } else {
            nouveau = StatutProjet.NON_COMMENCE;
        }

        projet.setStatut(nouveau);
        projetRepository.save(projet);
    }

    // ---------- méthodes privées ----------

    private Projet getProjet(Long id) {
        return projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable"));
    }

    private void verifierDates(ProjetRequest request) {
        if (request.getDateFin().isBefore(request.getDateDebut())) {
            throw new BusinessRuleException("La date de fin doit être postérieure ou égale à la date de début");
        }
    }

    private ProjetResponse toResponse(Projet projet) {
        return projetMapper.toResponse(projet, tacheRepository.countByProjetId(projet.getId()));
    }
}