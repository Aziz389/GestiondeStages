package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;

/** La base elle-même refuse les doublons, même si un service oublie de vérifier. */
class ContraintesUniciteTest extends RepositoryTestBase {

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private StageRepository stages;

    @Test
    void refuseUnEmailDejaUtiliseMemeParUnAutreTypeDeCompte() {
        enseignant("prof", "Informatique");

        Etudiant doublon = remplir(new Etudiant(), "autre", Role.ETUDIANT);
        doublon.setMatricule("MAT-autre");
        doublon.setEmail("prof@test.tn");

        assertThatThrownBy(() -> etudiants.saveAndFlush(doublon))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void refuseUnMatriculeDejaUtilise() {
        etudiant("ali", null);

        Etudiant doublon = remplir(new Etudiant(), "sami", Role.ETUDIANT);
        doublon.setMatricule("MAT-ali");

        assertThatThrownBy(() -> etudiants.saveAndFlush(doublon))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void refuseUnDeuxiemeStagePourLeMemeEtudiant() {
        Etudiant ali = etudiant("ali", null);
        stage(ali, entreprise("TechNova"));

        Stage second = new Stage();
        second.setSujet("Second stage");
        second.setDateDebut(LocalDate.of(2027, 7, 1));
        second.setDateFin(LocalDate.of(2027, 8, 31));
        second.setEtudiant(ali);
        second.setEntreprise(entreprise("BioLab"));

        assertThatThrownBy(() -> stages.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
