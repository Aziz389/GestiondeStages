package tn.iit.stages.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import tn.iit.stages.dto.AvancementRequest;
import tn.iit.stages.dto.EnseignantRequest;
import tn.iit.stages.dto.EtudiantRequest;
import tn.iit.stages.dto.ReunionRequest;
import tn.iit.stages.dto.StageRequest;
import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutReunion;
import tn.iit.stages.entity.StatutStage;

/** Conversion des ...Request en entités. */
class RequestMappersTest {

    private final StageMapper stageMapper = new StageMapper();
    private final SuiviMapper suiviMapper = new SuiviMapper();

    @Test
    void leRoleEstFixeParLeServeur() {
        Etudiant etudiant = new EtudiantMapper(stageMapper).toEntity(new EtudiantRequest(
                " Modele ", "Amine", "amine@example.com", "valeur-de-test", "ETU-001", "", null));

        assertThat(etudiant.getRole()).isEqualTo(Role.ETUDIANT);
        assertThat(etudiant.getNom()).isEqualTo("Modele");
        assertThat(etudiant.getFiliere()).isNull();
        assertThat(etudiant.isActif()).isTrue();

        assertThat(new EnseignantMapper().toEntity(new EnseignantRequest(
                "Exemple", "Leila", "leila@example.com", "valeur-de-test", null, null, null)).getRole())
                .isEqualTo(Role.ENSEIGNANT);
    }

    @Test
    void unNouveauStageEstEnAttente() {
        Stage stage = stageMapper.toEntity(new StageRequest(
                "Sujet", "  ", LocalDate.of(2026, 10, 5), LocalDate.of(2027, 2, 26), null, 1L, 2L));

        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
        assertThat(stage.getDateFin()).isEqualTo(LocalDate.of(2027, 2, 26));
        assertThat(stage.getDescription()).isNull();
    }

    @Test
    void laDateDUnAvancementEstCelleDuJour() {
        Avancement avancement = suiviMapper.toEntity(new AvancementRequest("Travail", 40, null));

        assertThat(avancement.getPourcentage()).isEqualTo(40);
        assertThat(avancement.getDate()).isNotNull();
    }

    @Test
    void uneNouvelleReunionEstPlanifiee() {
        Reunion reunion = suiviMapper.toEntity(
                new ReunionRequest(LocalDateTime.of(2027, 1, 8, 14, 0), "", "Démonstration"));

        assertThat(reunion.getStatut()).isEqualTo(StatutReunion.PLANIFIEE);
        assertThat(reunion.getLieu()).isNull();
        assertThat(reunion.getOrdreDuJour()).isEqualTo("Démonstration");
    }
}
