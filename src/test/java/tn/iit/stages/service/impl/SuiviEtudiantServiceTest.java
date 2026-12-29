package tn.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static tn.iit.stages.service.impl.Donnees.ETUDIANT;
import static tn.iit.stages.service.impl.Donnees.STAGE;
import static tn.iit.stages.service.impl.Donnees.stageEnCours;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class SuiviEtudiantServiceTest {

    @Mock
    private StageRepository stages;
    @Mock
    private AvancementRepository avancements;
    @Mock
    private LivrableRepository livrables;
    @Mock
    private ReglesStage regles;
    @InjectMocks
    private SuiviEtudiantServiceImpl service;

    private final Stage stage = stageEnCours(StatutEtape.A_FAIRE);

    @BeforeEach
    void leStageDeLEtudiant() {
        lenient().when(stages.findByEtudiantId(ETUDIANT)).thenReturn(Optional.of(stage));
    }

    @Test
    void regle7_lePourcentageNeBaissePas() {
        declarer(40);

        assertThrows(RegleMetierException.class, () -> declarer(39));
        assertDoesNotThrow(() -> declarer(40));
        assertEquals(2, stage.getAvancements().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void regle7_lePourcentageEstEntre0Et100(int pourcentage) {
        assertThrows(RegleMetierException.class, () -> declarer(pourcentage));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://exemple.tn/rapport.pdf", "HTTPS://drive.exemple.com/d/1?x=2#p3"})
    void regle8_lesAdressesWebSontAcceptees(String lien) {
        deposer(lien, null);

        assertEquals(lien, stage.getLivrables().getFirst().getLien());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"rapport.pdf", "www.exemple.tn", "ftp://exemple.tn/a", "javascript:alert(1)",
            "https://", "https://exemple.tn/mon rapport", "https://drive.google.com@pirate.tn/a"})
    void regle8_lesAutresLiensSontRefuses(String lien) {
        assertThrows(RegleMetierException.class, () -> deposer(lien, null));
    }

    @Test
    void lEtapeDoitAppartenirAuStage() {
        deposer("https://exemple.tn", 101L);
        assertEquals(101L, stage.getLivrables().getFirst().getEtape().getId());

        assertThrows(RegleMetierException.class, () -> deposer("https://exemple.tn", 999L));
    }

    @Test
    void leSuiviEstFigeHorsDUnStageEnCours() {
        stage.setStatut(StatutStage.ANNULE);

        assertThrows(RegleMetierException.class, () -> declarer(10));
        assertThrows(RegleMetierException.class, () -> deposer("https://exemple.tn", null));
    }

    @Test
    void sansStageRienNEstDeclare() {
        assertThrows(RessourceIntrouvableException.class,
                () -> service.declarerAvancement(50L, new Avancement(), null));
    }

    @Test
    void leDernierAvancementDuJourEstEnTete() {
        Avancement matin = avancement(1L, 20, LocalDate.now());
        Avancement soir = avancement(2L, 30, LocalDate.now());
        Avancement hier = avancement(3L, 10, LocalDate.now().minusDays(1));
        when(avancements.findByStageIdOrderByDateDesc(STAGE)).thenReturn(List.of(matin, soir, hier));

        assertEquals(List.of(soir, matin, hier), service.findAvancements(STAGE));
    }

    private void declarer(int pourcentage) {
        service.declarerAvancement(ETUDIANT, avancement(null, pourcentage, LocalDate.now()), null);
    }

    private void deposer(String lien, Long etapeId) {
        Livrable livrable = new Livrable();
        livrable.setLien(lien);
        service.deposerLivrable(ETUDIANT, livrable, etapeId);
    }

    private static Avancement avancement(Long id, int pourcentage, LocalDate date) {
        Avancement avancement = new Avancement();
        avancement.setId(id);
        avancement.setPourcentage(pourcentage);
        avancement.setDate(date);
        return avancement;
    }
}
