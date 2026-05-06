package com.example.etudiants.controller;

import com.example.etudiants.dto.EtudiantDTO;
import com.example.etudiants.service.EtudiantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
@CrossOrigin(origins = "*")
public class EtudiantController {
    private final EtudiantService service;

    public EtudiantController(EtudiantService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Liste tous les étudiants, avec filtre par année d'inscription")
    @ApiResponse(responseCode = "200", description = "Étudiants récupérés avec succès")
    public List<EtudiantDTO> getAll(@RequestParam(required = false) Integer annee) {
        return service.findAll(annee);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère un étudiant par identifiant")
    public ResponseEntity<EtudiantDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Crée un nouvel étudiant")
    public ResponseEntity<EtudiantDTO> create(@RequestBody EtudiantDTO dto) {
        EtudiantDTO created = service.create(dto);
        return ResponseEntity.created(URI.create("/api/etudiants/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Met à jour un étudiant")
    public ResponseEntity<EtudiantDTO> update(@PathVariable Long id, @RequestBody EtudiantDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un étudiant")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
