package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import tn.iit.stages.config.DataInitializer;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;

/** Vérifie le contenu des données de démonstration et le respect des règles métier. */
class DataInitializerTest extends RepositoryTestBase {

    @Autowired
    private UtilisateurRepository utilisateurs;

    @Autowired
    private AdminRepository admins;

    @Autowired
    private EnseignantRepository enseignants;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private EntrepriseRepository entreprises;

    @Autowired
    private StageRepository stages;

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

    @Autowired
    private ObjectProvider<PasswordEncoder> encodeurs;

    private DataInitializer initialiseur;

    @BeforeEach
    void inserer() {
        initialiseur = new DataInitializer(
                utilisateurs, admins, enseignants, etudiants, entreprises, stages, encodeurs);
        initialiseur.run();
        em.flush();
        em.clear();
    }

    @Test
    void insereLeContenuAttenduUneSeuleFois() {
        initialiseur.run();

        assertThat(admins.count()).isEqualTo(1);
        assertThat(enseignants.count()).isEqualTo(3);
        assertThat(etudiants.count()).isEqualTo(6);
        assertThat(etudiants.findByEncadrantIsNull()).hasSize(1);
        assertThat(entreprises.count()).isEqualTo(4);
        assertThat(stages.count()).isEqualTo(6);
        assertThat(etapes.count()).isEqualTo(24);
        assertThat(reunions.count()).isEqualTo(2);
        assertThat(observations.count()).isEqualTo(3);
    }

    @Test
    void enregistreLesLiensVersLesEtapesEtLesReunions() {
        assertThat(avancements.findAll()).allSatisfy(a -> assertThat(a.getEtape()).isNotNull());
        assertThat(livrables.findAll()).allSatisfy(l -> assertThat(l.getEtape()).isNotNull());
        assertThat(observations.findAll()).filteredOn(o -> o.getReunion() != null).hasSize(1);
    }

    @Test
    void respecteLesReglesMetier() {
        for (Stage stage : stages.findAll()) {
            var statuts = stage.getEtapes().stream().map(EtapeStage::getStatut).toList();

            // Une étape n'est validée que si la précédente l'est aussi.
            for (int i = 1; i < statuts.size(); i++) {
                if (statuts.get(i) == StatutEtape.VALIDEE) {
                    assertThat(statuts.get(i - 1)).isEqualTo(StatutEtape.VALIDEE);
                }
            }
            // Toutes les étapes validées : le stage est terminé (ou déjà validé).
            boolean toutValide = statuts.stream().allMatch(s -> s == StatutEtape.VALIDEE);
            boolean fini = stage.getStatut() == StatutStage.TERMINE || stage.getStatut() == StatutStage.VALIDE;
            assertThat(fini).isEqualTo(toutValide);

            assertThat(stage.getDateFin()).isAfter(stage.getDateDebut());

            // Seul l'encadrant de l'étudiant écrit des observations.
            for (Observation observation : stage.getObservations()) {
                assertThat(observation.getAuteur()).isEqualTo(stage.getEtudiant().getEncadrant());
            }
        }
    }

    @Test
    void hacheLesMotsDePasseEnBCrypt() {
        var admin = utilisateurs.findByEmail("admin@stages.test").orElseThrow();

        assertThat(admin.getMotDePasse()).startsWith("$2");
        assertThat(new BCryptPasswordEncoder().matches("Admin@123", admin.getMotDePasse())).isTrue();
    }
}
