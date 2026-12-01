package com.example.gestionprojets.controller;

import com.example.gestionprojets.dto.request.EmployeRequest;
import com.example.gestionprojets.dto.response.EmployeResponse;
import com.example.gestionprojets.service.EmployeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CHEF_PROJET')")
public class EmployeController {

    private final EmployeService employeService;

    @PostMapping
    public ResponseEntity<EmployeResponse> creer(@Valid @RequestBody EmployeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeService.creer(request));
    }

    @GetMapping
    public List<EmployeResponse> findAll() {
        return employeService.findAll();
    }

    @GetMapping("/{id}")
    public EmployeResponse findById(@PathVariable Long id) {
        return employeService.findById(id);
    }

    @PutMapping("/{id}")
    public EmployeResponse modifier(@PathVariable Long id, @Valid @RequestBody EmployeRequest request) {
        return employeService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        employeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}