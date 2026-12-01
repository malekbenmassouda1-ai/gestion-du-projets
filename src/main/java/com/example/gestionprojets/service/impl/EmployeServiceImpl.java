package com.example.gestionprojets.service.impl;

import com.example.gestionprojets.dto.request.EmployeRequest;
import com.example.gestionprojets.dto.response.EmployeResponse;
import com.example.gestionprojets.entity.Employe;
import com.example.gestionprojets.entity.Tache;
import com.example.gestionprojets.enums.StatutTache;
import com.example.gestionprojets.exception.BusinessRuleException;
import com.example.gestionprojets.exception.DuplicateResourceException;
import com.example.gestionprojets.exception.ResourceNotFoundException;
import com.example.gestionprojets.mapper.UtilisateurMapper;
import com.example.gestionprojets.repository.EmployeRepository;
import com.example.gestionprojets.repository.TacheRepository;
import com.example.gestionprojets.repository.UtilisateurRepository;
import com.example.gestionprojets.service.EmployeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements EmployeService {

    private final EmployeRepository employeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TacheRepository tacheRepository;
    private final PasswordEncoder passwordEncoder;
    private final UtilisateurMapper utilisateurMapper;

    @Override
    public EmployeResponse creer(EmployeRequest request) {
        if (request.getMotDePasse() == null || request.getMotDePasse().isBlank()) {
            throw new BusinessRuleException("Le mot de passe est obligatoire");
        }
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email déjà utilisé");
        }

        Employe employe = new Employe();
        employe.setNom(request.getNom());
        employe.setEmail(request.getEmail());
        employe.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));

        return utilisateurMapper.toEmployeResponse(employeRepository.save(employe));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeResponse> findAll() {
        return employeRepository.findAll().stream().map(utilisateurMapper::toEmployeResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeResponse findById(Long id) {
        return utilisateurMapper.toEmployeResponse(getEmploye(id));
    }

    @Override
    public EmployeResponse modifier(Long id, EmployeRequest request) {
        Employe employe = getEmploye(id);

        if (utilisateurRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateResourceException("Email déjà utilisé");
        }

        employe.setNom(request.getNom());
        employe.setEmail(request.getEmail());
        if (request.getMotDePasse() != null && !request.getMotDePasse().isBlank()) {
            employe.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        }

        return utilisateurMapper.toEmployeResponse(employeRepository.save(employe));
    }

    @Override
    public void supprimer(Long id) {
        Employe employe = getEmploye(id);

        if (tacheRepository.existsByEmployeIdAndStatut(id, StatutTache.EN_COURS)) {
            throw new BusinessRuleException("Impossible de supprimer un employé qui a des tâches en cours");
        }

        // Les autres tâches de l'employé sont désaffectées
        List<Tache> taches = tacheRepository.findByEmployeId(id);
        for (Tache t : taches) {
            t.setEmploye(null);
        }
        tacheRepository.saveAll(taches);

        employeRepository.delete(employe);
    }

    // ---------- méthodes privées ----------

    private Employe getEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable"));
    }
}