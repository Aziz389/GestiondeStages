package tn.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.TypeObservation;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtapeService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.ObservationService;
import tn.iit.stages.service.ReunionService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.StatistiqueService;
import tn.iit.stages.service.Statistiques;
import tn.iit.stages.service.SuiviEtudiantService;

/** Les services avec une vraie base (H2) : ce que les mocks ne montrent pas (cascades, clés étrangères). */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ServicesIntegrationTest {

    @Autowired
    private EtudiantService etudiants;
    @Autowired
    private EnseignantService enseignants;
    @Autowired
    private EntrepriseService entreprises;
    @Autowired
    private StageService stages;
    @Autowired
    private EtapeService etapes;
    @Autowired
    private SuiviEtudiantService suivi;
    @Autowired
    private ReunionService reunions;
    @Autowired
    private ObservationService observations;
    @Autowired
    private StatistiqueService statistiques;
    @Autowired
    private PasswordEncoder encodeur;
    @Autowired
    private EntityManager em;

    private Long lina;
    private Long nadia;
    private Long atlas;
    private Long stage;

    @BeforeEach
    void unStageEnCours() {
        nadia = enseignants.create(compte(new Enseignant(), "nadia")).getId();
        lina = etudiants.create(etudiant("lina", "M1")).getId();
        etudiants.affecterEncadrant(lina, nadia);
        atlas = entreprises.create(entreprise("Atlas")).getId();
        stage = stages.create(Donnees.nouveauStage(), lina, atlas).getId();
        stages.changerStatut(stage, StatutStage.EN_COURS);
        recharger();
    }

    @AfterEach
    void deconnecter() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void unStageDuDebutALaFin() {
        connecter("lina");
        for (EtapeStage etape : etapes.findByStage(stage)) {
            etapes.soumettre(etape.getId(), lina);
            etapes.valider(etape.getId(), nadia, "Bien");
        }
        recharger();

        Stage termine = stages.findByEtudiant(lina);
        assertEquals(StatutStage.TERMINE, termine.getStatut());
        assertEquals(4, termine.getEtapes().size());

        Statistiques chiffres = statistiques.getStatistiques();
        assertEquals(1, chiffres.nbStages());
        assertEquals(1, chiffres.stagesParStatut().get(StatutStage.TERMINE));
        assertEquals(0, chiffres.stagesParStatut().get(StatutStage.EN_COURS));
        assertEquals(Map.of("Atlas", 1L), chiffres.stagesParEntreprise());
        assertEquals(0, chiffres.nbEtudiantsNonAffectes());
        assertEquals(100.0, chiffres.tauxEtapesValidees());
    }

    @Test
    void leSuiviEstEnregistreAvecSesLiens() {
        connecter("lina");
        Long etape = etapes.findByStage(stage).getFirst().getId();
        Avancement avancement = new Avancement();
        avancement.setDescription("Analyse");
        avancement.setPourcentage(30);
        suivi.declarerAvancement(lina, avancement, etape);
        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport");
        livrable.setLien("https://exemple.tn/rapport");
        suivi.deposerLivrable(lina, livrable, null);
        Long reunion = reunions.planifier(stage, nadia, reunion()).getId();
        Long observation = observations.ajouter(stage, nadia, observation(), reunion).getId();
        recharger();

        assertEquals(etape, suivi.findAvancements(stage).getFirst().getEtape().getId());
        assertEquals(1, suivi.findLivrables(stage).size());
        assertEquals(reunion, reunions.findAVenir(nadia).getFirst().getId());
        assertEquals(reunion, observations.findByStage(stage).getFirst().getReunion().getId());

        // Liste déjà chargée, comme quand une page affiche le stage : la suppression doit marcher quand même.
        assertEquals(1, stages.findById(stage).getObservations().size());
        observations.delete(observation, nadia);
        recharger();
        assertTrue(observations.findByStage(stage).isEmpty());

        stages.delete(stage);
        recharger();
        assertThrows(RessourceIntrouvableException.class, () -> stages.findById(stage));
    }

    @Test
    void modifierUnStagePeutChangerSonEntreprise() {
        connecter("lina");
        Entreprise zen = entreprises.create(entreprise("Zen"));
        Stage saisie = Donnees.nouveauStage();
        saisie.setSujet("Nouveau sujet");
        saisie.setEntreprise(zen);

        stages.update(stage, saisie);
        recharger();
        assertEquals("Zen", stages.findById(stage).getEntreprise().getNom());
        assertEquals("Nouveau sujet", stages.findById(stage).getSujet());

        // Sans entreprise dans la saisie (c'est le cas de l'API), elle ne change pas.
        stages.update(stage, Donnees.nouveauStage());
        recharger();
        assertEquals("Zen", stages.findById(stage).getEntreprise().getNom());
    }

    @Test
    void unAutreEtudiantNeLitRienDuStage() {
        etudiants.create(etudiant("sami", "M2"));
        Long reunion = reunions.planifier(stage, nadia, reunion()).getId();
        connecter("sami");

        assertThrows(AccesRefuseException.class, () -> stages.findById(stage));
        assertThrows(AccesRefuseException.class, () -> stages.findByEtudiant(lina));
        assertThrows(AccesRefuseException.class, () -> etapes.findByStage(stage));
        assertThrows(AccesRefuseException.class, () -> suivi.findAvancements(stage));
        assertThrows(AccesRefuseException.class, () -> suivi.findLivrables(stage));
        assertThrows(AccesRefuseException.class, () -> reunions.findByStage(stage));
        assertThrows(AccesRefuseException.class, () -> reunions.findById(reunion));
        assertThrows(AccesRefuseException.class, () -> observations.findByStage(stage));
    }

    @Test
    void lesMotsDePasseSontHachesEtGardes() {
        String hache = etudiants.findById(lina).getMotDePasse();
        assertNotEquals("secret-lina", hache);
        assertTrue(encodeur.matches("secret-lina", hache));

        Etudiant sansMotDePasse = etudiant("lina", "m1");
        sansMotDePasse.setMotDePasse(null);
        assertEquals(hache, etudiants.update(lina, sansMotDePasse).getMotDePasse());
        assertTrue(encodeur.matches("secret-lina2", etudiants.update(lina, avecMotDePasse("secret-lina2"))
                .getMotDePasse()));

        Etudiant vide = etudiant("vide", "M9");
        vide.setMotDePasse(" ");
        assertThrows(RegleMetierException.class, () -> etudiants.create(vide));
        Etudiant tropLong = etudiant("long", "M9");
        tropLong.setMotDePasse("é".repeat(37)); // 37 caractères, mais 74 octets
        assertThrows(RegleMetierException.class, () -> etudiants.create(tropLong));
    }

    @Test
    void lEmailEtLeMatriculeSontUniques() {
        assertThrows(DoublonException.class, () -> etudiants.create(etudiant("lina", "M2")));
        assertThrows(DoublonException.class, () -> etudiants.create(etudiant("sami", "M1")));
        assertThrows(DoublonException.class, () -> enseignants.create(compte(new Enseignant(), "lina")));

        Long sami = etudiants.create(etudiant("sami", "M2")).getId();
        assertThrows(DoublonException.class, () -> etudiants.update(sami, etudiant("lina", "M2")));
        assertThrows(DoublonException.class, () -> etudiants.update(sami, etudiant("sami", "M1")));
        assertEquals("M3", etudiants.update(sami, etudiant("sami", "M3")).getMatricule());
    }

    @Test
    void leRoleEstImposeParLeService() {
        Etudiant pirate = etudiant("pirate", "M8");
        pirate.setRole(Role.ADMIN);

        assertEquals(Role.ETUDIANT, etudiants.create(pirate).getRole());
    }

    @Test
    void onNeSupprimePasCeQuiEstUtilise() {
        assertThrows(RegleMetierException.class, () -> etudiants.delete(lina));
        assertThrows(RegleMetierException.class, () -> entreprises.delete(atlas));
        assertThrows(RegleMetierException.class, () -> enseignants.delete(nadia));
    }

    @Test
    void onNeSupprimePasUnAncienEncadrantAuteurDObservations() {
        observations.ajouter(stage, nadia, observation(), null);
        Long karim = enseignants.create(compte(new Enseignant(), "karim")).getId();
        etudiants.affecterEncadrant(lina, karim);
        recharger();

        assertThrows(RegleMetierException.class, () -> enseignants.delete(nadia));
    }

    @Test
    void onSupprimeCeQuiNEstPasUtilise() {
        Long karim = enseignants.create(compte(new Enseignant(), "karim")).getId();
        Long sami = etudiants.create(etudiant("sami", "M2")).getId();
        Long zen = entreprises.create(entreprise("Zen")).getId();

        enseignants.delete(karim);
        etudiants.delete(sami);
        entreprises.delete(zen);
        recharger();

        assertThrows(RessourceIntrouvableException.class, () -> enseignants.findById(karim));
        assertThrows(RessourceIntrouvableException.class, () -> etudiants.findById(sami));
        assertThrows(RessourceIntrouvableException.class, () -> entreprises.findById(zen));
    }

    /** Écrit en base et oublie les objets en mémoire : la suite relit vraiment la base. */
    private void recharger() {
        em.flush();
        em.clear();
    }

    private static void connecter(String nom) {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(nom + "@test.tn", null));
    }

    private static <T extends Utilisateur> T compte(T compte, String nom) {
        compte.setNom(nom);
        compte.setPrenom("Test");
        compte.setEmail(nom + "@test.tn");
        compte.setMotDePasse("secret-" + nom);
        return compte;
    }

    private static Etudiant etudiant(String nom, String matricule) {
        Etudiant etudiant = compte(new Etudiant(), nom);
        etudiant.setMatricule(matricule);
        return etudiant;
    }

    private static Etudiant avecMotDePasse(String motDePasse) {
        Etudiant etudiant = etudiant("lina", "M1");
        etudiant.setMotDePasse(motDePasse);
        return etudiant;
    }

    private static Entreprise entreprise(String nom) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        return entreprise;
    }

    private static Reunion reunion() {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(LocalDateTime.now().plusDays(3));
        return reunion;
    }

    private static Observation observation() {
        Observation observation = new Observation();
        observation.setType(TypeObservation.OBSERVATION);
        observation.setContenu("Bon travail");
        return observation;
    }
}
