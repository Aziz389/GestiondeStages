package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.TypeObservation;
import tn.iit.stages.entity.Utilisateur;

@DataJpaTest
@ActiveProfiles("test")
class StageCascadeTest {

    @Autowired
    private TestEntityManager em;

    @Test
    void supprimerUnStageSupprimeSonSuiviMaisPasLEtudiant() {
        Enseignant enseignant = remplir(new Enseignant(), Role.ENSEIGNANT, "prof@test.tn");
        em.persist(enseignant);
        Etudiant etudiant = remplir(new Etudiant(), Role.ETUDIANT, "etudiant@test.tn");
        etudiant.setMatricule("M1");
        etudiant.setEncadrant(enseignant);
        em.persist(etudiant);
        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Entreprise test");
        em.persist(entreprise);

        Stage stage = new Stage();
        stage.setSujet("Sujet");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);

        EtapeStage etape = new EtapeStage();
        etape.setTitre("Conception");
        etape.setOrdre(1);
        stage.ajouterEtape(etape);

        Avancement avancement = new Avancement();
        avancement.setDescription("Début");
        avancement.setPourcentage(10);
        avancement.setEtape(etape);
        stage.ajouterAvancement(avancement);

        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport");
        livrable.setLien("https://exemple.tn/rapport");
        livrable.setEtape(etape);
        stage.ajouterLivrable(livrable);

        Reunion reunion = new Reunion();
        reunion.setDateHeure(LocalDateTime.of(2027, 3, 1, 10, 0));
        stage.ajouterReunion(reunion);

        Observation observation = new Observation();
        observation.setContenu("Bon début");
        observation.setType(TypeObservation.OBSERVATION);
        observation.setAuteur(enseignant);
        observation.setReunion(reunion);
        stage.ajouterObservation(observation);

        em.persist(stage);
        em.flush();
        em.clear();

        // Les liens doivent être en base, sinon l'ordre de suppression ne serait pas testé.
        assertThat(em.find(Avancement.class, avancement.getId()).getEtape()).isNotNull();
        assertThat(em.find(Livrable.class, livrable.getId()).getEtape()).isNotNull();
        assertThat(em.find(Observation.class, observation.getId()).getReunion()).isNotNull();
        em.clear();

        em.remove(em.find(Stage.class, stage.getId()));
        em.flush();
        em.clear();

        assertThat(em.find(Stage.class, stage.getId())).isNull();
        assertThat(em.find(EtapeStage.class, etape.getId())).isNull();
        assertThat(em.find(Avancement.class, avancement.getId())).isNull();
        assertThat(em.find(Livrable.class, livrable.getId())).isNull();
        assertThat(em.find(Reunion.class, reunion.getId())).isNull();
        assertThat(em.find(Observation.class, observation.getId())).isNull();
        assertThat(em.find(Etudiant.class, etudiant.getId())).isNotNull();
        assertThat(em.find(Entreprise.class, entreprise.getId())).isNotNull();
    }

    private <T extends Utilisateur> T remplir(T utilisateur, Role role, String email) {
        utilisateur.setNom("Nom");
        utilisateur.setPrenom("Prenom");
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse("valeur-de-test");
        utilisateur.setRole(role);
        return utilisateur;
    }
}
