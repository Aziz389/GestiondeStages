package tn.iit.stages.service.impl;

import java.time.LocalDate;

import tn.iit.stages.entity.Admin;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;

/** Objets communs aux tests des services, sans base de données. */
final class Donnees {

    static final Long ETUDIANT = 1L;
    static final Long ENCADRANT = 2L;
    static final Long AUTRE_ENSEIGNANT = 3L;
    static final Long STAGE = 10L;

    private Donnees() {
    }

    static Admin admin() {
        Admin admin = new Admin();
        admin.setId(99L);
        admin.setRole(Role.ADMIN);
        return admin;
    }

    static Enseignant enseignant(Long id) {
        Enseignant enseignant = new Enseignant();
        enseignant.setId(id);
        enseignant.setRole(Role.ENSEIGNANT);
        enseignant.setEmail("prof" + id + "@test.tn");
        return enseignant;
    }

    static Etudiant etudiant(Long id) {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(id);
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setEmail("etudiant" + id + "@test.tn");
        etudiant.setMatricule("M" + id);
        return etudiant;
    }

    /** Stage de ETUDIANT, suivi par ENCADRANT. Les étapes ont les ids 101, 102... */
    static Stage stageEnCours(StatutEtape... statutsDesEtapes) {
        Etudiant etudiant = etudiant(ETUDIANT);
        etudiant.setEncadrant(enseignant(ENCADRANT));
        Stage stage = nouveauStage();
        stage.setId(STAGE);
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(etudiant);
        for (StatutEtape statut : statutsDesEtapes) {
            EtapeStage etape = new EtapeStage();
            etape.setOrdre(stage.getEtapes().size() + 1);
            etape.setId(100L + etape.getOrdre());
            etape.setStatut(statut);
            stage.ajouterEtape(etape);
        }
        return stage;
    }

    /** Tel que saisi dans un formulaire : ni id, ni étudiant, ni entreprise. */
    static Stage nouveauStage() {
        Stage stage = new Stage();
        stage.setSujet("Portail RH");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        return stage;
    }
}
