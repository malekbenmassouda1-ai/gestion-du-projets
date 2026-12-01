package com.example.gestionprojets.dto.response;

public record LoginResponse(String token, Long id, String nom, String email, String role) {}