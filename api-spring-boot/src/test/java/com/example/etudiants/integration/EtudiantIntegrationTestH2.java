package com.example.etudiants.integration;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import com.example.etudiants.entity.Departement;
import com.example.etudiants.entity.Etudiant;
import com.example.etudiants.repository.DepartementRepository;
import com.example.etudiants.repository.EtudiantRepository;

/**
 * Integration tests using H2 in-memory database.
 * No Docker or Testcontainers required.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
class EtudiantIntegrationTestH2 {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private DepartementRepository departementRepository;

    private Departement departement;

    @BeforeEach
    void setUp() {
        departement = new Departement("Informatique");
        departement = departementRepository.save(departement);
    }

    @Test
    void shouldPersistAndRetrieveEtudiant() {
        // Given
        Etudiant etudiant = new Etudiant(
                "A123456",
                "Alice Dupont",
                LocalDate.of(2000, 5, 15),
                "alice@example.com",
                2020,
                departement
        );

        // When
        Etudiant saved = etudiantRepository.save(etudiant);

        // Then
        Etudiant retrieved = etudiantRepository.findById(saved.getId()).orElse(null);
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getCin()).isEqualTo("A123456");
        assertThat(retrieved.getNom()).isEqualTo("Alice Dupont");
        assertThat(retrieved.getEmail()).isEqualTo("alice@example.com");
        assertThat(retrieved.getDepartement().getNom()).isEqualTo("Informatique");
    }

    @Test
    void shouldCalculateAgeCorrectly() {
        // Given
        Etudiant etudiant = new Etudiant(
                "B789012",
                "Bob Martin",
                LocalDate.of(2000, 1, 1),
                "bob@example.com",
                2020,
                departement
        );

        // When
        int age = etudiant.age();

        // Then
        assertThat(age).isGreaterThanOrEqualTo(24);
    }

    @Test
    void shouldFindEtudiantsByAnneePremiereInscription() {
        // Given
        Etudiant etudiant1 = new Etudiant(
                "C345678",
                "Charlie Brown",
                LocalDate.of(2001, 3, 20),
                "charlie@example.com",
                2021,
                departement
        );

        Etudiant etudiant2 = new Etudiant(
                "D901234",
                "Diana Prince",
                LocalDate.of(2002, 7, 10),
                "diana@example.com",
                2022,
                departement
        );

        etudiantRepository.save(etudiant1);
        etudiantRepository.save(etudiant2);

        // When
        List<Etudiant> etudiants2021 = etudiantRepository.findByAnneePremiereInscription(2021);

        // Then
        assertThat(etudiants2021).hasSize(1);
        assertThat(etudiants2021.get(0).getNom()).isEqualTo("Charlie Brown");
    }
}
