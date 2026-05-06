package com.example.etudiants.steps;

import com.example.etudiants.entity.Etudiant;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDate;
import java.time.Period;

public class EtudiantSteps {
    private Etudiant etudiant;
    private int age;

    @Given("un étudiant avec la date de naissance \"{string}\"")
    public void un_etudiant_avec_la_date_de_naissance(String dateNaissance) {
        this.etudiant = new Etudiant();
        this.etudiant.setDateNaissance(LocalDate.parse(dateNaissance));
    }

    @When("on calcule son âge")
    public void on_calcule_son_age() {
        this.age = etudiant.age();
    }

    @Then("l'âge retourné doit être correct")
    public void l_age_retourne_doit_etre_correct() {
        int expectedAge = Period.between(etudiant.getDateNaissance(), LocalDate.now()).getYears();
        Assertions.assertEquals(expectedAge, age);
    }
}
