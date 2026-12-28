package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.TypeObservation;

class SuiviRepositoryTest extends RepositoryTestBase {

    private static final LocalDate JANVIER = LocalDate.of(2027, 1, 10);
    private static final LocalDate MARS = LocalDate.of(2027, 3, 10);

    @Autowired
    private EtapeStageRepository etapes;

    @Autowired
    private AvancementRepository avancements;

    @Autowired
    private LivrableRepository livrables;

    @Autowired
    private ReunionRepository reunions;

    @Autowired
    private ObservationRepository observations;

    @Test
    void trieLesEtapesDUnStageEtLesCompteParStatut() {
        Stage stage = stage("ali");
        EtapeStage deuxieme = etape(stage, 2, StatutEtape.A_FAIRE);
        EtapeStage premiere = etape(stage, 1, StatutEtape.VALIDEE);
        etape(stage("sami"), 1, StatutEtape.A_FAIRE);

        assertThat(etapes.findByStageIdOrderByOrdreAsc(stage.getId())).containsExactly(premiere, deuxieme);
        assertThat(etapes.countByStatut(StatutEtape.A_FAIRE)).isEqualTo(2);
        assertThat(etapes.countByStatut(StatutEtape.VALIDEE)).isEqualTo(1);
    }

    @Test
    void listeLesAvancementsDuPlusRecentAuPlusAncien() {
        Stage stage = stage("ali");
        Avancement ancien = avancement(stage, JANVIER);
        Avancement recent = avancement(stage, MARS);
        avancement(stage("sami"), MARS);

        assertThat(avancements.findByStageIdOrderByDateDesc(stage.getId())).containsExactly(recent, ancien);
    }

    @Test
    void listeLesLivrablesDuPlusRecentAuPlusAncien() {
        Stage stage = stage("ali");
        Livrable ancien = livrable(stage, JANVIER);
        Livrable recent = livrable(stage, MARS);
        livrable(stage("sami"), MARS);

        assertThat(livrables.findByStageIdOrderByDateDepotDesc(stage.getId())).containsExactly(recent, ancien);
    }

    @Test
    void listeLesReunionsDUnStageEtCellesAVenirDUnEncadrant() {
        Enseignant prof = enseignant("prof", "Informatique");
        Stage stage = stage(etudiant("ali", prof), entreprise("TechNova"));
        Reunion passee = reunion(stage, JANVIER.atTime(10, 0));
        Reunion aVenir = reunion(stage, MARS.atTime(10, 0));
        reunion(stage("sami"), MARS.atTime(10, 0));

        assertThat(reunions.findByStageIdOrderByDateHeureDesc(stage.getId())).containsExactly(aVenir, passee);
        assertThat(reunions.findByStageEtudiantEncadrantIdAndDateHeureAfter(
                prof.getId(), LocalDate.of(2027, 2, 1).atStartOfDay()))
                .containsExactly(aVenir);
    }

    @Test
    void listeLesObservationsDeLaPlusRecenteALaPlusAncienne() {
        Enseignant prof = enseignant("prof", "Informatique");
        Stage stage = stage("ali");
        Observation ancienne = observation(stage, prof, JANVIER);
        Observation recente = observation(stage, prof, MARS);
        observation(stage("sami"), prof, MARS);

        assertThat(observations.findByStageIdOrderByDateDesc(stage.getId())).containsExactly(recente, ancienne);
    }

    private EtapeStage etape(Stage stage, int ordre, StatutEtape statut) {
        EtapeStage etape = new EtapeStage();
        etape.setTitre("Étape " + ordre);
        etape.setOrdre(ordre);
        etape.setStatut(statut);
        stage.ajouterEtape(etape);
        return em.persist(etape);
    }

    private Avancement avancement(Stage stage, LocalDate date) {
        Avancement avancement = new Avancement();
        avancement.setDescription("Travail");
        avancement.setDate(date);
        stage.ajouterAvancement(avancement);
        return em.persist(avancement);
    }

    private Livrable livrable(Stage stage, LocalDate date) {
        Livrable livrable = new Livrable();
        livrable.setTitre("Livrable");
        livrable.setLien("https://exemple.tn/livrable");
        livrable.setDateDepot(date);
        stage.ajouterLivrable(livrable);
        return em.persist(livrable);
    }

    private Reunion reunion(Stage stage, LocalDateTime dateHeure) {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(dateHeure);
        stage.ajouterReunion(reunion);
        return em.persist(reunion);
    }

    private Observation observation(Stage stage, Enseignant auteur, LocalDate date) {
        Observation observation = new Observation();
        observation.setContenu("Remarque");
        observation.setType(TypeObservation.OBSERVATION);
        observation.setAuteur(auteur);
        observation.setDate(date);
        stage.ajouterObservation(observation);
        return em.persist(observation);
    }
}
