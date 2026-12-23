package tn.iit.stages.repository;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.Utilisateur;

/** Configuration et données communes aux tests des repositories (base H2). */
@DataJpaTest
@ActiveProfiles("test")
abstract class RepositoryTestBase {

    @Autowired
    protected TestEntityManager em;

    protected Enseignant enseignant(String nom, String departement) {
        Enseignant enseignant = remplir(new Enseignant(), nom, Role.ENSEIGNANT);
        enseignant.setDepartement(departement);
        return em.persist(enseignant);
    }

    protected Etudiant etudiant(String nom, Enseignant encadrant) {
        Etudiant etudiant = remplir(new Etudiant(), nom, Role.ETUDIANT);
        etudiant.setMatricule("MAT-" + nom);
        etudiant.setEncadrant(encadrant);
        return em.persist(etudiant);
    }

    protected Entreprise entreprise(String nom) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        return em.persist(entreprise);
    }

    protected Stage stage(Etudiant etudiant, Entreprise entreprise) {
        Stage stage = new Stage();
        stage.setSujet("Sujet de " + etudiant.getNom());
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        return em.persist(stage);
    }

    /** Un stage complet quand le test ne s'intéresse ni à l'étudiant ni à l'entreprise. */
    protected Stage stage(String nomEtudiant) {
        return stage(etudiant(nomEtudiant, null), entreprise("Entreprise de " + nomEtudiant));
    }

    /** Remplit les champs communs d'un compte, sans l'enregistrer. */
    protected <T extends Utilisateur> T remplir(T utilisateur, String nom, Role role) {
        utilisateur.setNom(nom);
        utilisateur.setPrenom("Prenom");
        utilisateur.setEmail(nom + "@test.tn");
        utilisateur.setMotDePasse("valeur-de-test");
        utilisateur.setRole(role);
        return utilisateur;
    }
}
