package com.example.gestionprojets.service;

import com.example.gestionprojets.dto.request.TacheRequest;
import com.example.gestionprojets.dto.response.TacheResponse;
import com.example.gestionprojets.enums.Priorite;
import com.example.gestionprojets.enums.StatutTache;

import java.util.List;

public interface TacheService {

    TacheResponse creer(TacheRequest request);

    List<TacheResponse> findAll();

    TacheResponse findById(Long id);

    TacheResponse modifier(Long id, TacheRequest request);

    void supprimer(Long id);

    TacheResponse changerStatut(Long id, StatutTache statut, Long utilisateurId, boolean estChef);

    TacheResponse changerPriorite(Long id, Priorite priorite);

    TacheResponse affecter(Long id, Long employeId);

    TacheResponse desaffecter(Long id);
}