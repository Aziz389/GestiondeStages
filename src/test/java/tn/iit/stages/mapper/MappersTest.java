package tn.iit.stages.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.iit.stages.dto.AvancementDTO;
import tn.iit.stages.dto.EtapeDTO;
import tn.iit.stages.dto.EtudiantDTO;
import tn.iit.stages.dto.EtudiantSuiviDTO;
import tn.iit.stages.dto.LivrableDTO;
import tn.iit.stages.dto.ObservationDTO;
import tn.iit.stages.dto.StageDetailDTO;
import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.TypeObservation;

/** Tests unitaires : ni Spring ni base de données, les mappers sont de simples classes. */
class MappersTest {

    private final StageMapper stageMapper = new StageMapper();
    private final EtudiantMapper etudiantMapper = new EtudiantMapper(stageMapper);
    private final SuiviMapper suiviMapper = new SuiviMapper();

    private Enseignant encadrant;
    private Etudiant etudiant;
    private Stage stage;
    private EtapeStage etape;

    @BeforeEach
    void preparer() {
        encadrant = new Enseignant();
        encadrant.setId(1L);
        encadrant.setPrenom("Leila");
        encadrant.setNom("Exemple");

        etudiant = new Etudiant();
        etudiant.setId(2L);
        etudiant.setPrenom("Amine");
        etudiant.setNom("Modele");
        etudiant.setMatricule("ETU-001");
        etudiant.setEncadrant(encadrant);

        Entreprise entreprise = new Entreprise();
        entreprise.setId(3L);
        entreprise.setNom("Entreprise test");

        stage = new Stage();
        stage.setId(4L);
        stage.setSujet("Sujet");
        stage.setDateDebut(LocalDate.of(2026, 10, 5));
        stage.setDateFin(LocalDate.of(2027, 2, 26));
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);

        etape = new EtapeStage();
        etape.setId(5L);
        etape.setTitre("Conception");
        etape.setOrdre(1);
        etape.setStatut(StatutEtape.SOUMISE);
        stage.ajouterEtape(etape);
    }

    @Test
    void leDetailDUnStageContientLesNomsEtLesEtapes() {
        StageDetailDTO dto = stageMapper.toDetailDto(stage);

        assertThat(dto.etudiantNom()).isEqualTo("Amine Modele");
        assertThat(dto.entrepriseNom()).isEqualTo("Entreprise test");
        assertThat(dto.encadrantNom()).isEqualTo("Leila Exemple");
        assertThat(dto.statut()).isEqualTo(StatutStage.EN_COURS);
        assertThat(dto.etapes()).containsExactly(
                new EtapeDTO(5L, "Conception", 1, null, StatutEtape.SOUMISE, null, null));
    }

    @Test
    void unEtudiantSansEncadrantNeProvoquePasDErreur() {
        etudiant.setEncadrant(null);

        EtudiantDTO dto = etudiantMapper.toDto(etudiant);

        assertThat(dto.encadrantId()).isNull();
        assertThat(dto.encadrantNom()).isNull();
        assertThat(stageMapper.toDto(stage).encadrantNom()).isNull();
    }

    @Test
    void leSuiviContientLeStageOuNull() {
        EtudiantSuiviDTO avecStage = etudiantMapper.toSuiviDto(etudiant, stage);
        EtudiantSuiviDTO sansStage = etudiantMapper.toSuiviDto(etudiant, null);

        assertThat(avecStage.stage().sujet()).isEqualTo("Sujet");
        assertThat(sansStage.stage()).isNull();
        assertThat(sansStage.matricule()).isEqualTo("ETU-001");
    }

    @Test
    void lEtapeDUnAvancementOuDUnLivrableEstOptionnelle() {
        Avancement avancement = new Avancement();
        avancement.setDescription("Début");
        avancement.setPourcentage(40);
        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport");
        livrable.setLien("https://example.com/rapport");

        assertThat(suiviMapper.toDto(avancement).etapeTitre()).isNull();
        assertThat(suiviMapper.toDto(livrable).etapeId()).isNull();

        avancement.setEtape(etape);
        livrable.setEtape(etape);
        AvancementDTO avancementDto = suiviMapper.toDto(avancement);
        LivrableDTO livrableDto = suiviMapper.toDto(livrable);

        assertThat(avancementDto.pourcentage()).isEqualTo(40);
        assertThat(avancementDto.etapeTitre()).isEqualTo("Conception");
        assertThat(livrableDto.lien()).isEqualTo("https://example.com/rapport");
        assertThat(livrableDto.etapeId()).isEqualTo(5L);
    }

    @Test
    void uneObservationPorteSonAuteurEtLaDateDeLaReunion() {
        Reunion reunion = new Reunion();
        reunion.setId(6L);
        reunion.setDateHeure(LocalDateTime.of(2026, 11, 18, 10, 0));
        Observation observation = new Observation();
        observation.setType(TypeObservation.RECOMMANDATION);
        observation.setContenu("À compléter");
        observation.setAuteur(encadrant);

        assertThat(suiviMapper.toDto(observation).reunionId()).isNull();

        observation.setReunion(reunion);
        ObservationDTO dto = suiviMapper.toDto(observation);

        assertThat(dto.auteurNom()).isEqualTo("Leila Exemple");
        assertThat(dto.reunionId()).isEqualTo(6L);
        assertThat(dto.reunionDate()).isEqualTo(reunion.getDateHeure());
    }
}
