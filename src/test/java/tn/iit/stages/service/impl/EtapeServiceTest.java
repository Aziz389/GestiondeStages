package tn.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static tn.iit.stages.entity.StatutEtape.A_FAIRE;
import static tn.iit.stages.entity.StatutEtape.EN_COURS;
import static tn.iit.stages.entity.StatutEtape.REJETEE;
import static tn.iit.stages.entity.StatutEtape.SOUMISE;
import static tn.iit.stages.entity.StatutEtape.VALIDEE;
import static tn.iit.stages.service.impl.Donnees.AUTRE_ENSEIGNANT;
import static tn.iit.stages.service.impl.Donnees.ENCADRANT;
import static tn.iit.stages.service.impl.Donnees.ETUDIANT;
import static tn.iit.stages.service.impl.Donnees.stageEnCours;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.repository.EtapeStageRepository;

@ExtendWith(MockitoExtension.class)
class EtapeServiceTest {

    @Mock
    private EtapeStageRepository etapes;
    @Mock
    private ReglesStage regles;
    @InjectMocks
    private EtapeServiceImpl service;

    @Test
    void regle1_seulLencadrantDecide() {
        Long id = enregistree(stageEnCours(SOUMISE), 1);

        assertThrows(AccesRefuseException.class, () -> service.valider(id, AUTRE_ENSEIGNANT, null));
        assertThrows(AccesRefuseException.class, () -> service.rejeter(id, AUTRE_ENSEIGNANT, null));
    }

    @Test
    void regle2_unEtudiantNeSoumetQueSesEtapes() {
        Long id = enregistree(stageEnCours(A_FAIRE), 1);

        assertThrows(AccesRefuseException.class, () -> service.soumettre(id, 50L));
        assertEquals(SOUMISE, service.soumettre(id, ETUDIANT).getStatut());
    }

    @ParameterizedTest
    @EnumSource(value = StatutEtape.class, names = "SOUMISE", mode = EnumSource.Mode.EXCLUDE)
    void regle5_onNeDecideQueDUneEtapeSoumise(StatutEtape statut) {
        Long id = enregistree(stageEnCours(statut), 1);

        assertThrows(RegleMetierException.class, () -> service.valider(id, ENCADRANT, null));
        assertThrows(RegleMetierException.class, () -> service.rejeter(id, ENCADRANT, null));
    }

    @Test
    void regle5_lEtapePrecedenteDoitEtreValidee() {
        Long id = enregistree(stageEnCours(SOUMISE, SOUMISE), 2);

        assertThrows(RegleMetierException.class, () -> service.valider(id, ENCADRANT, null));
    }

    @Test
    void regle6_laDerniereValidationTermineLeStage() {
        Stage stage = stageEnCours(SOUMISE, SOUMISE);

        EtapeStage premiere = service.valider(enregistree(stage, 1), ENCADRANT, "  Bien  ");
        assertEquals(VALIDEE, premiere.getStatut());
        assertEquals(LocalDate.now(), premiere.getDateValidation());
        assertEquals("Bien", premiere.getCommentaireValidation());
        assertEquals(StatutStage.EN_COURS, stage.getStatut());

        service.valider(enregistree(stage, 2), ENCADRANT, " ");
        assertNull(stage.getEtapes().get(1).getCommentaireValidation());
        assertEquals(StatutStage.TERMINE, stage.getStatut());
    }

    @Test
    void uneEtapeRejeteePeutEtreSoumiseANouveau() {
        Long id = enregistree(stageEnCours(SOUMISE), 1);

        assertEquals(REJETEE, service.rejeter(id, ENCADRANT, "À compléter").getStatut());
        assertEquals(SOUMISE, service.soumettre(id, ETUDIANT).getStatut());
        assertThrows(RegleMetierException.class, () -> service.soumettre(id, ETUDIANT));
    }

    @ParameterizedTest
    @EnumSource(value = StatutStage.class, names = "EN_COURS", mode = EnumSource.Mode.EXCLUDE)
    void leSuiviEstFigeHorsDUnStageEnCours(StatutStage statut) {
        Stage stage = stageEnCours(EN_COURS, SOUMISE);
        stage.setStatut(statut);

        Long aSoumettre = enregistree(stage, 1);
        assertThrows(RegleMetierException.class, () -> service.soumettre(aSoumettre, ETUDIANT));
        Long aValider = enregistree(stage, 2);
        assertThrows(RegleMetierException.class, () -> service.rejeter(aValider, ENCADRANT, null));
    }

    private Long enregistree(Stage stage, int ordre) {
        EtapeStage etape = stage.getEtapes().get(ordre - 1);
        when(etapes.findById(etape.getId())).thenReturn(Optional.of(etape));
        return etape.getId();
    }
}
