package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Stage;

class OrphanRemovalTest extends RepositoryTestBase {

    @Test
    void retirerUneEtapeDeLaListeDuStageLaSupprimeDeLaBase() {
        Stage stage = stage("ali");
        EtapeStage gardee = etape("Cahier des charges", 1);
        EtapeStage retiree = etape("Conception", 2);
        stage.ajouterEtape(gardee);
        stage.ajouterEtape(retiree);
        em.flush();
        em.clear();

        // Aucun appel à delete : retirer l'étape de la liste suffit.
        em.find(Stage.class, stage.getId()).getEtapes()
                .removeIf(etape -> etape.getId().equals(retiree.getId()));
        em.flush();
        em.clear();

        assertThat(em.find(EtapeStage.class, retiree.getId())).isNull();
        assertThat(em.find(EtapeStage.class, gardee.getId())).isNotNull();
    }

    private EtapeStage etape(String titre, int ordre) {
        EtapeStage etape = new EtapeStage();
        etape.setTitre(titre);
        etape.setOrdre(ordre);
        return etape;
    }
}
