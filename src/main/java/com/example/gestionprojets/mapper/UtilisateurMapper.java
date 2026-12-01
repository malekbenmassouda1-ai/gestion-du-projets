package com.example.gestionprojets.mapper;

import com.example.gestionprojets.dto.response.EmployeResponse;
import com.example.gestionprojets.entity.Employe;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {

    public EmployeResponse toEmployeResponse(Employe employe) {
        return new EmployeResponse(employe.getId(), employe.getNom(), employe.getEmail());
    }
}