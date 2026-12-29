package tn.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static tn.iit.stages.service.impl.Donnees.ETUDIANT;
import static tn.iit.stages.service.impl.Donnees.STAGE;
import static tn.iit.stages.service.impl.Donnees.etudiant;
import static tn.iit.stages.service.impl.Donnees.nouveauStage;
import static tn.iit.stages.service.impl.Donnees.stageEnCours;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;

@ExtendWith(MockitoExtension.class)
class StageServiceTest {

    private static final Long ENTREPRISE = 5L;

    @Mock
    private StageRepository stages;
    @Mock
    private EtudiantService etudiants;
    @Mock
    private EntrepriseService entreprises;
    @Mock
    private ReglesStage regles;
    @InjectMocks
    private StageServiceImpl service;

    @Test
    void regle3_unEtudiantAAuPlusUnStage() {
        when(stages.findByEtudiantId(ETUDIANT)).thenReturn(Optional.of(stageEnCours()));

        assertThrows(RegleMetierException.class, () -> service.create(nouveauStage(), ETUDIANT, ENTREPRISE));
        verify(stages, never()).save(any());
    }

    @Test
    void regle3_laFinDoitEtreApresLeDebut() {
        Stage memeJour = nouveauStage();
        memeJour.setDateFin(memeJour.getDateDebut());
        Stage sansFin = nouveauStage();
        sansFin.setDateFin(null);

        for (Stage saisie : List.of(memeJour, sansFin)) {
            assertThrows(RegleMetierException.class, () -> service.create(saisie, ETUDIANT, ENTREPRISE));
            assertThrows(RegleMetierException.class, () -> service.update(STAGE, saisie));
        }
    }

    @Test
    void regle4_leStageEstCreeAvecSesQuatreEtapes() {
        when(etudiants.findById(ETUDIANT)).thenReturn(etudiant(ETUDIANT));
        when(stages.save(any())).thenAnswer(appel -> appel.getArgument(0));

        Stage stage = service.create(nouveauStage(), ETUDIANT, ENTREPRISE);

        assertEquals(List.of("Cahier des charges", "Conception", "Réalisation", "Rapport final"),
                stage.getEtapes().stream().map(EtapeStage::getTitre).toList());
        assertEquals(List.of(1, 2, 3, 4), stage.getEtapes().stream().map(EtapeStage::getOrdre).toList());
        assertEquals(StatutStage.EN_ATTENTE, stage.getStatut());
        assertEquals(ETUDIANT, stage.getEtudiant().getId());
    }

    @Test
    void unStageNeDemarrePasSansEncadrant() {
        Stage stage = stageEnCours();
        stage.setStatut(StatutStage.EN_ATTENTE);
        when(regles.trouver(STAGE)).thenReturn(stage);

        assertEquals(StatutStage.EN_COURS, service.changerStatut(STAGE, StatutStage.EN_COURS).getStatut());

        stage.getEtudiant().setEncadrant(null);
        assertThrows(RegleMetierException.class, () -> service.changerStatut(STAGE, StatutStage.EN_COURS));
    }

    @Test
    void unStageNeSeTerminePasAvecUneEtapeNonValidee() {
        when(regles.trouver(STAGE)).thenReturn(stageEnCours(StatutEtape.VALIDEE, StatutEtape.SOUMISE));

        assertThrows(RegleMetierException.class, () -> service.changerStatut(STAGE, StatutStage.TERMINE));
        assertThrows(RegleMetierException.class, () -> service.changerStatut(STAGE, StatutStage.VALIDE));
        assertEquals(StatutStage.ANNULE, service.changerStatut(STAGE, StatutStage.ANNULE).getStatut());
    }

    @Test
    void unEtudiantSansStageDonneIntrouvable() {
        assertThrows(RessourceIntrouvableException.class, () -> service.findByEtudiant(ETUDIANT));
    }
}
