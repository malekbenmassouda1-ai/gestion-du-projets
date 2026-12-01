package com.example.gestionprojets.controller;

import com.example.gestionprojets.dto.request.LoginRequest;
import com.example.gestionprojets.dto.response.LoginResponse;
import com.example.gestionprojets.entity.Utilisateur;
import com.example.gestionprojets.repository.UtilisateurRepository;
import com.example.gestionprojets.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Utilisateur u = utilisateurRepository.findByEmail(request.getEmail()).orElse(null);

        if (u == null || !passwordEncoder.matches(request.getMotDePasse(), u.getMotDePasse())) {
            return ResponseEntity.status(401).body(Map.of("message", "Email ou mot de passe incorrect"));
        }

        String role = u.getRole().name();
        String token = jwtService.generateToken(u.getEmail(), u.getId(), role);
        return ResponseEntity.ok(new LoginResponse(token, u.getId(), u.getNom(), u.getEmail(), role));
    }
}