package com.example.etudiants.unit;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.etudiants.dto.EtudiantDTO;
import com.example.etudiants.entity.Departement;
import com.example.etudiants.entity.Etudiant;
import com.example.etudiants.exception.ResourceNotFoundException;
import com.example.etudiants.mapper.EtudiantMapper;
import com.example.etudiants.repository.EtudiantRepository;
import com.example.etudiants.service.DepartementService;
import com.example.etudiants.service.EtudiantService;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

    @Mock
    private EtudiantRepository repository;

    @Mock
    private DepartementService departementService;

    @InjectMocks
    private EtudiantService service;

    private Etudiant etudiant;
    private EtudiantDTO etudiantDTO;
    private Departement departement;

    @BeforeEach
    void setUp() {
        departement = new Departement();
        departement.setId(1L);
        departement.setNom("Informatique");

        etudiant = new Etudiant();
        etudiant.setId(1L);
        etudiant.setCin("12345678");
        etudiant.setNom("Dupont");
        etudiant.setDateNaissance(LocalDate.of(2000, 1, 1));
        etudiant.setEmail("dupont@example.com");
        etudiant.setAnneePremiereInscription(2023);
        etudiant.setDepartement(departement);

        etudiantDTO = EtudiantMapper.toDto(etudiant);
    }

    @Test
    void shouldReturnAllEtudiants() {
        // given
        when(repository.findAll()).thenReturn(Arrays.asList(etudiant));

        // when
        List<EtudiantDTO> result = service.findAll(null);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCin()).isEqualTo("12345678");
        verify(repository).findAll();
    }

    @Test
    void shouldReturnEtudiantsByAnnee() {
        // given
        when(repository.findByAnneePremiereInscription(2023)).thenReturn(Arrays.asList(etudiant));

        // when
        List<EtudiantDTO> result = service.findAll(2023);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAnneePremiereInscription()).isEqualTo(2023);
        verify(repository).findByAnneePremiereInscription(2023);
    }

    @Test
    void shouldReturnEtudiantById() {
        // given
        when(repository.findById(1L)).thenReturn(Optional.of(etudiant));

        // when
        EtudiantDTO result = service.findById(1L);

        // then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCin()).isEqualTo("12345678");
        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenEtudiantNotFound() {
        // given
        when(repository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> service.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Étudiant introuvable avec id=1");
    }

    @Test
    void shouldCreateEtudiant() {
        // given
        when(departementService.findEntityById(1L)).thenReturn(departement);
        when(repository.save(any(Etudiant.class))).thenReturn(etudiant);

        // when
        EtudiantDTO result = service.create(etudiantDTO);

        // then
        assertThat(result.getCin()).isEqualTo("12345678");
        assertThat(result.getNom()).isEqualTo("Dupont");
        verify(departementService).findEntityById(1L);
        verify(repository).save(any(Etudiant.class));
    }

    @Test
    void shouldUpdateEtudiant() {
        // given
        when(repository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(departementService.findEntityById(1L)).thenReturn(departement);
        when(repository.save(any(Etudiant.class))).thenReturn(etudiant);

        etudiantDTO.setNom("Martin");

        // when
        EtudiantDTO result = service.update(1L, etudiantDTO);

        // then
        assertThat(result.getNom()).isEqualTo("Martin"); // Le nom a été mis à jour
        verify(repository).findById(1L);
        verify(departementService).findEntityById(1L);
        verify(repository).save(any(Etudiant.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentEtudiant() {
        // given
        when(repository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> service.update(1L, etudiantDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Étudiant introuvable avec id=1");
    }

    @Test
    void shouldDeleteEtudiant() {
        // given
        when(repository.findById(1L)).thenReturn(Optional.of(etudiant));

        // when
        service.delete(1L);

        // then
        verify(repository).findById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentEtudiant() {
        // given
        when(repository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Étudiant introuvable avec id=1");
    }
}