package com.example.etudiants.service;

import com.example.etudiants.dto.EtudiantDTO;
import com.example.etudiants.entity.Departement;
import com.example.etudiants.entity.Etudiant;
import com.example.etudiants.event.EtudiantEvent;
import com.example.etudiants.kafka.KafkaProducerService;
import com.example.etudiants.exception.ResourceNotFoundException;
import com.example.etudiants.mapper.EtudiantMapper;
import com.example.etudiants.repository.EtudiantRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EtudiantService {
    private final EtudiantRepository repository;
    private final DepartementService departementService;
    private final KafkaProducerService kafkaProducerService;

    public EtudiantService(EtudiantRepository repository, DepartementService departementService, KafkaProducerService kafkaProducerService) {
        this.repository = repository;
        this.departementService = departementService;
        this.kafkaProducerService = kafkaProducerService;
    }

    @Cacheable(value = "etudiants", key = "#annee != null ? #annee : 'ALL'", unless = "#result == null || #result.isEmpty()")
    public List<EtudiantDTO> findAll(Integer annee) {
        List<Etudiant> etudiants;
        if (annee != null) {
            etudiants = repository.findByAnneePremiereInscription(annee);
        } else {
            etudiants = repository.findAll();
        }
        return etudiants.stream()
                .map(EtudiantMapper::toDto)
                .collect(Collectors.toList());
    }

    public EtudiantDTO findById(Long id) {
        Etudiant etudiant = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec id=" + id));
        return EtudiantMapper.toDto(etudiant);
    }

    @CacheEvict(value = "etudiants", allEntries = true)
    public EtudiantDTO create(EtudiantDTO dto) {
        Departement departement = departementService.findEntityById(dto.getDepartementId());
        Etudiant etudiant = EtudiantMapper.toEntity(dto, departement);
        Etudiant saved = repository.save(etudiant);
        EtudiantDTO result = EtudiantMapper.toDto(saved);
        kafkaProducerService.publishEtudiantCreated(new EtudiantEvent(saved.getId(), saved.getNom(), saved.getEmail(), LocalDateTime.now()));
        return result;
    }

    @CacheEvict(value = "etudiants", allEntries = true)
    public EtudiantDTO update(Long id, EtudiantDTO dto) {
        Etudiant existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec id=" + id));
        Departement departement = departementService.findEntityById(dto.getDepartementId());

        existing.setCin(dto.getCin());
        existing.setNom(dto.getNom());
        existing.setDateNaissance(dto.getDateNaissance());
        existing.setEmail(dto.getEmail());
        existing.setAnneePremiereInscription(dto.getAnneePremiereInscription());
        existing.setDepartement(departement);

        return EtudiantMapper.toDto(repository.save(existing));
    }

    @CacheEvict(value = "etudiants", allEntries = true)
    public void delete(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec id=" + id));
        repository.deleteById(id);
    }
}
