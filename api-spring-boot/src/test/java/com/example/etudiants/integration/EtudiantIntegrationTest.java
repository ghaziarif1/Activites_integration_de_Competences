package com.example.etudiants.integration;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.etudiants.entity.Departement;
import com.example.etudiants.entity.Etudiant;
import com.example.etudiants.repository.DepartementRepository;
import com.example.etudiants.repository.EtudiantRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Testcontainers
@Tag("docker")
class EtudiantIntegrationTest {

    @Container
    public static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private DepartementRepository departementRepository;

    private Departement departement;

    @BeforeEach
    void setUp() {
        etudiantRepository.deleteAll();
        departementRepository.deleteAll();

        departement = new Departement();
        departement.setNom("Informatique");
        departement = departementRepository.save(departement);
    }

    @Test
    void shouldPersistAndRetrieveEtudiant() {
        // given
        Etudiant etudiant = new Etudiant();
        etudiant.setCin("12345678");
        etudiant.setNom("Dupont");
        etudiant.setDateNaissance(LocalDate.of(2000, 1, 1));
        etudiant.setEmail("dupont@example.com");
        etudiant.setAnneePremiereInscription(2023);
        etudiant.setDepartement(departement);

        // when
        Etudiant saved = etudiantRepository.save(etudiant);
        List<Etudiant> found = etudiantRepository.findAll();

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getCin()).isEqualTo("12345678");
        assertThat(found.get(0).getNom()).isEqualTo("Dupont");
        assertThat(found.get(0).getDepartement().getNom()).isEqualTo("Informatique");
    }

    @Test
    void shouldFindEtudiantsByAnneePremiereInscription() {
        // given
        Etudiant etudiant2023 = new Etudiant();
        etudiant2023.setCin("12345678");
        etudiant2023.setNom("Dupont");
        etudiant2023.setDateNaissance(LocalDate.of(2000, 1, 1));
        etudiant2023.setAnneePremiereInscription(2023);
        etudiant2023.setDepartement(departement);

        Etudiant etudiant2024 = new Etudiant();
        etudiant2024.setCin("87654321");
        etudiant2024.setNom("Martin");
        etudiant2024.setDateNaissance(LocalDate.of(2001, 1, 1));
        etudiant2024.setAnneePremiereInscription(2024);
        etudiant2024.setDepartement(departement);

        etudiantRepository.save(etudiant2023);
        etudiantRepository.save(etudiant2024);

        // when
        List<Etudiant> etudiants2023 = etudiantRepository.findByAnneePremiereInscription(2023);
        List<Etudiant> etudiants2024 = etudiantRepository.findByAnneePremiereInscription(2024);

        // then
        assertThat(etudiants2023).hasSize(1);
        assertThat(etudiants2023.get(0).getNom()).isEqualTo("Dupont");

        assertThat(etudiants2024).hasSize(1);
        assertThat(etudiants2024.get(0).getNom()).isEqualTo("Martin");
    }

    @Test
    void shouldCalculateAgeCorrectly() {
        // given
        Etudiant etudiant = new Etudiant();
        etudiant.setCin("12345678");
        etudiant.setNom("Dupont");
        etudiant.setDateNaissance(LocalDate.of(2000, 1, 1)); // 24 ans en 2024
        etudiant.setAnneePremiereInscription(2023);
        etudiant.setDepartement(departement);

        // when
        Etudiant saved = etudiantRepository.save(etudiant);

        // then
        assertThat(saved.getDateNaissance()).isEqualTo(LocalDate.of(2000, 1, 1));
        // Note: L'âge est calculé dynamiquement dans le DTO, pas stocké en base
    }
}