package tn.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static tn.iit.stages.service.impl.Donnees.AUTRE_ENSEIGNANT;
import static tn.iit.stages.service.impl.Donnees.ENCADRANT;
import static tn.iit.stages.service.impl.Donnees.STAGE;
import static tn.iit.stages.service.impl.Donnees.stageEnCours;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutReunion;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;

@ExtendWith(MockitoExtension.class)
class ReunionEtObservationServiceTest {

    private static final Long REUNION = 20L;
    private static final Long OBSERVATION = 30L;

    @Mock
    private ReunionRepository reunions;
    @Mock
    private ObservationRepository observations;
    @Mock
    private ReglesStage regles;
    @InjectMocks
    private ReunionServiceImpl reunionService;
    @InjectMocks
    private ObservationServiceImpl observationService;

    private final Stage stage = stageEnCours();

    @BeforeEach
    void leStage() {
        lenient().when(regles.trouver(STAGE)).thenReturn(stage);
        lenient().when(observations.save(any())).thenAnswer(appel -> appel.getArgument(0));
    }

    @Test
    void regle1_seulLencadrantGereLesReunions() {
        reunionEnregistree(StatutReunion.PLANIFIEE, 1);

        assertThrows(AccesRefuseException.class,
                () -> reunionService.planifier(STAGE, AUTRE_ENSEIGNANT, new Reunion()));
        assertThrows(AccesRefuseException.class,
                () -> reunionService.update(REUNION, AUTRE_ENSEIGNANT, new Reunion()));
        assertThrows(AccesRefuseException.class,
                () -> reunionService.marquerEffectuee(REUNION, AUTRE_ENSEIGNANT, "Bilan"));
        assertThrows(AccesRefuseException.class, () -> reunionService.annuler(REUNION, AUTRE_ENSEIGNANT));
    }

    @Test
    void regle1_seulLencadrantAjouteDesObservations() {
        assertThrows(AccesRefuseException.class,
                () -> observationService.ajouter(STAGE, AUTRE_ENSEIGNANT, new Observation(), null));

        Observation ajoutee = observationService.ajouter(STAGE, ENCADRANT, new Observation(), null);
        assertEquals(ENCADRANT, ajoutee.getAuteur().getId());
    }

    @ParameterizedTest
    @EnumSource(value = StatutReunion.class, names = "PLANIFIEE", mode = EnumSource.Mode.EXCLUDE)
    void uneReunionPasseeOuAnnuleeNeChangePlus(StatutReunion statut) {
        reunionEnregistree(statut, 1);

        assertThrows(RegleMetierException.class, () -> reunionService.update(REUNION, ENCADRANT, new Reunion()));
        assertThrows(RegleMetierException.class, () -> reunionService.marquerEffectuee(REUNION, ENCADRANT, "x"));
        assertThrows(RegleMetierException.class, () -> reunionService.annuler(REUNION, ENCADRANT));
    }

    @Test
    void lesReunionsAVenirSontPlanifieesEtDansLOrdre() {
        Reunion loin = reunion(StatutReunion.PLANIFIEE, 9);
        Reunion proche = reunion(StatutReunion.PLANIFIEE, 2);
        Reunion annulee = reunion(StatutReunion.ANNULEE, 1);
        when(reunions.findByStageEtudiantEncadrantIdAndDateHeureAfter(eq(ENCADRANT), any()))
                .thenReturn(List.of(loin, annulee, proche));

        assertEquals(List.of(proche, loin), reunionService.findAVenir(ENCADRANT));
    }

    @Test
    void lObservationNeCiteQuUneReunionDuStage() {
        stage.ajouterReunion(reunionEnregistree(StatutReunion.EFFECTUEE, 1));

        assertEquals(REUNION, observationService.ajouter(STAGE, ENCADRANT, new Observation(), REUNION)
                .getReunion().getId());
        assertThrows(RegleMetierException.class,
                () -> observationService.ajouter(STAGE, ENCADRANT, new Observation(), 999L));
    }

    @Test
    void seulLauteurSupprimeSonObservation() {
        Observation observation = observationService.ajouter(STAGE, ENCADRANT, new Observation(), null);
        when(observations.findById(OBSERVATION)).thenReturn(Optional.of(observation));

        assertThrows(AccesRefuseException.class, () -> observationService.delete(OBSERVATION, AUTRE_ENSEIGNANT));
        observationService.delete(OBSERVATION, ENCADRANT);
        assertTrue(stage.getObservations().isEmpty());
    }

    @Test
    void leSuiviEstFigeHorsDUnStageEnCours() {
        reunionEnregistree(StatutReunion.PLANIFIEE, 1);
        stage.setStatut(StatutStage.TERMINE);

        assertThrows(RegleMetierException.class, () -> reunionService.planifier(STAGE, ENCADRANT, new Reunion()));
        assertThrows(RegleMetierException.class, () -> reunionService.annuler(REUNION, ENCADRANT));
        assertThrows(RegleMetierException.class,
                () -> observationService.ajouter(STAGE, ENCADRANT, new Observation(), null));
    }

    private Reunion reunionEnregistree(StatutReunion statut, int dansJours) {
        Reunion reunion = reunion(statut, dansJours);
        lenient().when(reunions.findById(REUNION)).thenReturn(Optional.of(reunion));
        return reunion;
    }

    private Reunion reunion(StatutReunion statut, int dansJours) {
        Reunion reunion = new Reunion();
        reunion.setId(REUNION);
        reunion.setStatut(statut);
        reunion.setDateHeure(LocalDateTime.now().plusDays(dansJours));
        reunion.setStage(stage);
        return reunion;
    }
}
