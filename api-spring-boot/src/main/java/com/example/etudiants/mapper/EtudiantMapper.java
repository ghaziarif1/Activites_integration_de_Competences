package com.example.etudiants.mapper;

import com.example.etudiants.dto.EtudiantDTO;
import com.example.etudiants.entity.Departement;
import com.example.etudiants.entity.Etudiant;

public class EtudiantMapper {
    private EtudiantMapper() {
    }

    public static EtudiantDTO toDto(Etudiant etudiant) {
        if (etudiant == null) {
            return null;
        }
        EtudiantDTO dto = new EtudiantDTO();
        dto.setId(etudiant.getId());
        dto.setCin(etudiant.getCin());
        dto.setNom(etudiant.getNom());
        dto.setDateNaissance(etudiant.getDateNaissance());
        dto.setEmail(etudiant.getEmail());
        dto.setAnneePremiereInscription(etudiant.getAnneePremiereInscription());
        dto.setDepartementId(etudiant.getDepartement() != null ? etudiant.getDepartement().getId() : null);
        dto.setDepartementNom(etudiant.getDepartement() != null ? etudiant.getDepartement().getNom() : null);
        dto.setAge(etudiant.age());
        return dto;
    }

    public static Etudiant toEntity(EtudiantDTO dto, Departement departement) {
        if (dto == null) {
            return null;
        }
        Etudiant etudiant = new Etudiant();
        etudiant.setId(dto.getId());
        etudiant.setCin(dto.getCin());
        etudiant.setNom(dto.getNom());
        etudiant.setDateNaissance(dto.getDateNaissance());
        etudiant.setEmail(dto.getEmail());
        etudiant.setAnneePremiereInscription(dto.getAnneePremiereInscription());
        etudiant.setDepartement(departement);
        return etudiant;
    }
}
