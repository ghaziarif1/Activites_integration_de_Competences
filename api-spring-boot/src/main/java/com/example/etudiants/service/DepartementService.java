package com.example.etudiants.service;

import com.example.etudiants.dto.DepartementDTO;
import com.example.etudiants.entity.Departement;
import com.example.etudiants.exception.ResourceNotFoundException;
import com.example.etudiants.repository.DepartementRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartementService {
    private final DepartementRepository repository;

    public DepartementService(DepartementRepository repository) {
        this.repository = repository;
    }

    public List<DepartementDTO> findAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public DepartementDTO findById(Long id) {
        Departement departement = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Département introuvable avec id=" + id));
        return toDto(departement);
    }

    public DepartementDTO create(DepartementDTO dto) {
        Departement departement = new Departement(dto.getNom());
        return toDto(repository.save(departement));
    }

    public DepartementDTO update(Long id, DepartementDTO dto) {
        Departement departement = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Département introuvable avec id=" + id));
        departement.setNom(dto.getNom());
        return toDto(repository.save(departement));
    }

    public void delete(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Département introuvable avec id=" + id));
        repository.deleteById(id);
    }

    public Departement findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Département introuvable avec id=" + id));
    }

    private DepartementDTO toDto(Departement departement) {
        DepartementDTO dto = new DepartementDTO();
        dto.setId(departement.getId());
        dto.setNom(departement.getNom());
        return dto;
    }
}
