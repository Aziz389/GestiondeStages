package tn.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static tn.iit.stages.service.impl.Donnees.AUTRE_ENSEIGNANT;
import static tn.iit.stages.service.impl.Donnees.ENCADRANT;
import static tn.iit.stages.service.impl.Donnees.ETUDIANT;
import static tn.iit.stages.service.impl.Donnees.STAGE;
import static tn.iit.stages.service.impl.Donnees.admin;
import static tn.iit.stages.service.impl.Donnees.enseignant;
import static tn.iit.stages.service.impl.Donnees.etudiant;
import static tn.iit.stages.service.impl.Donnees.stageEnCours;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.UtilisateurCourantService;

/** Règle 2 : chacun ne voit que les stages qui le concernent. */
@ExtendWith(MockitoExtension.class)
class ReglesStageTest {

    @Mock
    private StageRepository stages;
    @Mock
    private UtilisateurCourantService utilisateurCourant;
    @InjectMocks
    private ReglesStage regles;

    private final Stage stage = stageEnCours();

    @Test
    void ladminLencadrantEtLetudiantVoientLeStage() {
        when(stages.findById(STAGE)).thenReturn(Optional.of(stage));
        for (Utilisateur lecteur : List.of(admin(), enseignant(ENCADRANT), etudiant(ETUDIANT))) {
            when(utilisateurCourant.getUtilisateurCourant()).thenReturn(lecteur);
            assertEquals(stage, regles.lire(STAGE));
        }
    }

    @Test
    void lesAutresNeLeVoientPas() {
        when(stages.findById(STAGE)).thenReturn(Optional.of(stage));
        for (Utilisateur lecteur : List.of(enseignant(AUTRE_ENSEIGNANT), etudiant(50L))) {
            when(utilisateurCourant.getUtilisateurCourant()).thenReturn(lecteur);
            assertThrows(AccesRefuseException.class, () -> regles.lire(STAGE));
        }
    }

    @Test
    void sansEncadrantAucunEnseignantNeLeVoit() {
        stage.getEtudiant().setEncadrant(null);
        when(stages.findById(STAGE)).thenReturn(Optional.of(stage));
        when(utilisateurCourant.getUtilisateurCourant()).thenReturn(enseignant(ENCADRANT));

        assertThrows(AccesRefuseException.class, () -> regles.lire(STAGE));
    }

    @Test
    void unStageInconnuEstIntrouvable() {
        assertThrows(RessourceIntrouvableException.class, () -> regles.lire(STAGE));
    }
}
