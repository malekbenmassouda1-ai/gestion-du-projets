package com.example.gestionprojets.config;

import com.example.gestionprojets.entity.Administrateur;
import com.example.gestionprojets.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!utilisateurRepository.existsByEmail("admin@test.com")) {
            Administrateur admin = new Administrateur();
            admin.setNom("Admin");
            admin.setEmail("admin@test.com");
            admin.setMotDePasse(passwordEncoder.encode("admin123"));
            utilisateurRepository.save(admin);
        }
    }
}