package com.example.gestionprojets.service;

import com.example.gestionprojets.dto.request.EmployeRequest;
import com.example.gestionprojets.dto.response.EmployeResponse;

import java.util.List;

public interface EmployeService {

    EmployeResponse creer(EmployeRequest request);

    List<EmployeResponse> findAll();

    EmployeResponse findById(Long id);

    EmployeResponse modifier(Long id, EmployeRequest request);

    void supprimer(Long id);
}