package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;

class StageRepositoryTest extends RepositoryTestBase {

    @Autowired
    private StageRepository stages;

    @Test
    void trouveLesStagesParEtudiantEncadrantEtEntreprise() {
        Enseignant prof = enseignant("prof", "Informatique");
        Etudiant ali = etudiant("ali", prof);
        Entreprise technova = entreprise("TechNova");
        Stage stageAli = stage(ali, technova);
        Stage autre = stage("sami");

        assertThat(stages.findByEtudiantId(ali.getId())).contains(stageAli);
        assertThat(stages.findByEtudiantEncadrantId(prof.getId())).containsExactly(stageAli);
        assertThat(stages.findByEntrepriseId(technova.getId())).containsExactly(stageAli);
        assertThat(stages.findByEtudiantId(autre.getEtudiant().getId())).contains(autre);
    }

    @Test
    void compteLesStagesParStatut() {
        stage("ali");
        stage("sami").setStatut(StatutStage.EN_COURS);

        assertThat(stages.countByStatut(StatutStage.EN_ATTENTE)).isEqualTo(1);
        assertThat(stages.countByStatut(StatutStage.EN_COURS)).isEqualTo(1);
        assertThat(stages.countByStatut(StatutStage.TERMINE)).isZero();
    }

    @Test
    void compteLesStagesParEntreprise() {
        Entreprise technova = entreprise("TechNova");
        Entreprise biolab = entreprise("BioLab");
        entreprise("SansStage");
        stage(etudiant("ali", null), technova);
        stage(etudiant("sami", null), technova);
        stage(etudiant("mona", null), biolab);

        assertThat(stages.compterParEntreprise())
                .extracting(
                        StageRepository.StagesParEntreprise::getEntreprise,
                        StageRepository.StagesParEntreprise::getTotal)
                .containsExactlyInAnyOrder(tuple("TechNova", 2L), tuple("BioLab", 1L));
    }
}
