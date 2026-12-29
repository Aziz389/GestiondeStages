package tn.iit.stages.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.stages.entity.Admin;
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
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutReunion;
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
import tn.iit.stages.service.UtilisateurCourantService;

/** Routes, statuts HTTP et JSON de l'API. Les services sont simulés, les mappers sont les vrais. */
@WebMvcTest({
        EtudiantRestController.class, EnseignantRestController.class, EntrepriseRestController.class,
        StageRestController.class, EtapeRestController.class, ReunionRestController.class,
        ObservationRestController.class, StatistiqueRestController.class,
        EspaceEnseignantRestController.class, EspaceEtudiantRestController.class })
@ComponentScan("tn.iit.stages.mapper")
@Import(Acces.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ControleursRestTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EtudiantService etudiants;
    @MockitoBean
    private EnseignantService enseignants;
    @MockitoBean
    private EntrepriseService entreprises;
    @MockitoBean
    private StageService stages;
    @MockitoBean
    private EtapeService etapes;
    @MockitoBean
    private SuiviEtudiantService suivi;
    @MockitoBean
    private ReunionService reunions;
    @MockitoBean
    private ObservationService observations;
    @MockitoBean
    private StatistiqueService statistiques;
    @MockitoBean
    private UtilisateurCourantService utilisateurCourant;

    private Enseignant enseignant;
    private Etudiant etudiant;
    private Entreprise entreprise;
    private Stage stage;
    private EtapeStage etape;

    @BeforeEach
    void preparer() {
        enseignant = new Enseignant();
        enseignant.setId(2L);
        enseignant.setPrenom("Sami");
        enseignant.setNom("Test");
        enseignant.setMotDePasse("hash-secret");
        enseignant.setRole(Role.ENSEIGNANT);

        etudiant = new Etudiant();
        etudiant.setId(1L);
        etudiant.setPrenom("Amine");
        etudiant.setNom("Exemple");
        etudiant.setMatricule("ETU-001");
        etudiant.setMotDePasse("hash-secret");
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setEncadrant(enseignant);

        entreprise = new Entreprise();
        entreprise.setId(3L);
        entreprise.setNom("Entreprise Démo");

        stage = new Stage();
        stage.setId(10L);
        stage.setSujet("Application de suivi");
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);

        etape = new EtapeStage();
        etape.setId(20L);
        etape.setTitre("Conception");
        etape.setOrdre(2);
        etape.setStatut(StatutEtape.SOUMISE);
        stage.ajouterEtape(etape);
    }

    // --- Administrateur ---

    @Test
    void creeUnEtudiantSansRenvoyerSonMotDePasse() throws Exception {
        when(etudiants.create(any())).thenReturn(etudiant);
        envoyer(post("/api/etudiants"), """
                {"nom": "Exemple", "prenom": "Amine", "email": "amine@example.com",
                 "matricule": "ETU-001", "motDePasse": "secret"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.encadrantNom").value("Sami Test"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
        verify(etudiants).create(argThat(e -> "secret".equals(e.getMotDePasse())));
    }

    @Test
    void leMotDePasseEstObligatoireSeulementALaCreation() throws Exception {
        String sansMotDePasse = """
                {"nom": "Exemple", "prenom": "Amine", "email": "amine@example.com", "matricule": "ETU-001"}""";
        envoyer(post("/api/etudiants"), sansMotDePasse)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.motDePasse").value("ne doit pas être vide"));
        verifyNoInteractions(etudiants);

        when(etudiants.update(eq(1L), any())).thenReturn(etudiant);
        envoyer(put("/api/etudiants/1"), sansMotDePasse).andExpect(status().isOk());
    }

    @Test
    void listeAffecteEtSupprimeUnEtudiant() throws Exception {
        when(etudiants.findAll()).thenReturn(List.of(etudiant));
        when(etudiants.findById(1L)).thenReturn(etudiant);
        when(etudiants.affecterEncadrant(1L, 2L)).thenReturn(etudiant);
        mvc.perform(get("/api/etudiants")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/etudiants/1")).andExpect(jsonPath("$.matricule").value("ETU-001"));
        mvc.perform(put("/api/etudiants/1/encadrant/2")).andExpect(jsonPath("$.encadrantId").value(2));
        mvc.perform(delete("/api/etudiants/1")).andExpect(status().isNoContent());
        verify(etudiants).delete(1L);
    }

    @Test
    void gereLesEnseignants() throws Exception {
        when(enseignants.findAll()).thenReturn(List.of(enseignant));
        when(enseignants.findById(2L)).thenReturn(enseignant);
        when(enseignants.create(any())).thenReturn(enseignant);
        when(enseignants.update(eq(2L), any())).thenReturn(enseignant);
        String json = """
                {"nom": "Test", "prenom": "Sami", "email": "sami@example.com", "motDePasse": "secret"}""";
        mvc.perform(get("/api/enseignants")).andExpect(jsonPath("$[0].nom").value("Test"));
        mvc.perform(get("/api/enseignants/2")).andExpect(jsonPath("$.motDePasse").doesNotExist());
        envoyer(post("/api/enseignants"), json).andExpect(status().isCreated());
        envoyer(put("/api/enseignants/2"), json).andExpect(status().isOk());
        mvc.perform(delete("/api/enseignants/2")).andExpect(status().isNoContent());
        verify(enseignants).delete(2L);
    }

    @Test
    void gereEtChercheLesEntreprises() throws Exception {
        when(entreprises.findAll()).thenReturn(List.of(entreprise, entreprise));
        when(entreprises.search("démo")).thenReturn(List.of(entreprise));
        when(entreprises.findById(3L)).thenReturn(entreprise);
        when(entreprises.create(any())).thenReturn(entreprise);
        when(entreprises.update(eq(3L), any())).thenReturn(entreprise);
        mvc.perform(get("/api/entreprises")).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/entreprises").param("nom", " démo ")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/entreprises/3")).andExpect(jsonPath("$.nom").value("Entreprise Démo"));
        envoyer(post("/api/entreprises"), "{\"nom\": \"Entreprise Démo\"}").andExpect(status().isCreated());
        envoyer(put("/api/entreprises/3"), "{\"nom\": \"Entreprise Démo\"}").andExpect(status().isOk());
        mvc.perform(delete("/api/entreprises/3")).andExpect(status().isNoContent());
        verify(entreprises).delete(3L);
    }

    @Test
    void gereLesStages() throws Exception {
        connecter(admin());
        when(stages.findAll()).thenReturn(List.of(stage));
        when(stages.findById(10L)).thenReturn(stage);
        when(stages.create(any(), eq(1L), eq(3L))).thenReturn(stage);
        when(stages.update(eq(10L), any())).thenReturn(stage);
        when(stages.changerStatut(10L, StatutStage.VALIDE)).thenReturn(stage);
        String champs = "\"sujet\": \"Sujet\", \"dateDebut\": \"2026-10-05\", \"dateFin\": \"2027-02-26\"";
        mvc.perform(get("/api/stages")).andExpect(jsonPath("$[0].entrepriseNom").value("Entreprise Démo"));
        mvc.perform(get("/api/stages/10")).andExpect(jsonPath("$.etapes[0].titre").value("Conception"));
        envoyer(post("/api/stages"), "{" + champs + ", \"etudiantId\": 1, \"entrepriseId\": 3}")
                .andExpect(status().isCreated());
        envoyer(put("/api/stages/10"), "{" + champs + "}").andExpect(status().isOk());
        envoyer(patch("/api/stages/10/statut"), "{\"statut\": \"VALIDE\"}").andExpect(status().isOk());
        mvc.perform(delete("/api/stages/10")).andExpect(status().isNoContent());
        verify(stages).delete(10L);
    }

    @Test
    void donneLesStatistiques() throws Exception {
        when(statistiques.getStatistiques()).thenReturn(new Statistiques(
                4, Map.of(StatutStage.EN_COURS, 3L), Map.of("Entreprise Démo", 2L), 1, 37.5));
        mvc.perform(get("/api/statistiques"))
                .andExpect(jsonPath("$.nbStages").value(4))
                .andExpect(jsonPath("$.stagesParStatut.EN_COURS").value(3))
                .andExpect(jsonPath("$.tauxEtapesValidees").value(37.5));
    }

    // --- Enseignant ---

    @Test
    void donneMesEtudiantsAvecOuSansStage() throws Exception {
        connecter(enseignant);
        Etudiant sansStage = new Etudiant();
        sansStage.setId(5L);
        when(etudiants.findByEncadrant(2L)).thenReturn(List.of(etudiant, sansStage));
        when(stages.findByEncadrant(2L)).thenReturn(List.of(stage));
        mvc.perform(get("/api/enseignant/etudiants"))
                .andExpect(jsonPath("$[0].stage.id").value(10))
                .andExpect(jsonPath("$[1].stage").value(nullValue()));
    }

    @Test
    void valideRejetteEtSoumetUneEtape() throws Exception {
        connecter(enseignant);
        when(etapes.valider(20L, 2L, "Bien")).thenReturn(etape);
        when(etapes.rejeter(20L, 2L, "À revoir")).thenReturn(etape);
        when(etapes.soumettre(20L, 1L)).thenReturn(etape);
        envoyer(patch("/api/etapes/20/valider"), "{\"commentaire\": \"Bien\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(20));
        envoyer(patch("/api/etapes/20/rejeter"), "{\"commentaire\": \"À revoir\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(20));
        connecter(etudiant);
        mvc.perform(patch("/api/etapes/20/soumettre"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("SOUMISE"));
    }

    @Test
    void gereLesReunions() throws Exception {
        connecter(enseignant);
        Reunion reunion = new Reunion();
        reunion.setId(30L);
        reunion.setDateHeure(LocalDateTime.of(2027, 1, 12, 10, 0));
        reunion.setStatut(StatutReunion.PLANIFIEE);
        when(stages.findById(10L)).thenReturn(stage);
        when(reunions.findByStage(10L)).thenReturn(List.of(reunion));
        when(reunions.planifier(eq(10L), eq(2L), any())).thenReturn(reunion);
        when(reunions.update(eq(30L), eq(2L), any())).thenReturn(reunion);
        when(reunions.marquerEffectuee(30L, 2L, "Fait")).thenReturn(reunion);
        when(reunions.annuler(30L, 2L)).thenReturn(reunion);
        String json = "{\"dateHeure\": \"2027-01-12T10:00\", \"lieu\": \"Salle 1\"}"; // format de <input datetime-local>
        mvc.perform(get("/api/stages/10/reunions"))
                .andExpect(jsonPath("$[0].dateHeure").value("2027-01-12T10:00:00"));
        envoyer(post("/api/stages/10/reunions"), json).andExpect(status().isCreated());
        envoyer(put("/api/reunions/30"), json).andExpect(jsonPath("$.id").value(30));
        envoyer(patch("/api/reunions/30/effectuee"), "{\"compteRendu\": \"Fait\"}")
                .andExpect(jsonPath("$.id").value(30));
        mvc.perform(patch("/api/reunions/30/annuler"))
                .andExpect(jsonPath("$.id").value(30));
    }

    @Test
    void ajouteUneObservation() throws Exception {
        connecter(enseignant);
        Observation observation = new Observation();
        observation.setId(40L);
        observation.setType(TypeObservation.RECOMMANDATION);
        observation.setAuteur(enseignant);
        when(observations.ajouter(eq(10L), eq(2L), any(), eq(30L))).thenReturn(observation);
        when(stages.findById(10L)).thenReturn(stage);
        when(observations.findByStage(10L)).thenReturn(List.of(observation));
        envoyer(post("/api/stages/10/observations"), """
                {"type": "RECOMMANDATION", "contenu": "Ajouter des tests", "reunionId": 30}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.auteurNom").value("Sami Test"));
        mvc.perform(get("/api/stages/10/observations")).andExpect(jsonPath("$", hasSize(1)));
    }

    // --- Étudiant ---

    @Test
    void donneALEtudiantSonStageEtSonSuivi() throws Exception {
        connecter(etudiant);
        when(stages.findByEtudiant(1L)).thenReturn(stage);
        when(suivi.findAvancements(10L)).thenReturn(List.of(new Avancement()));
        when(suivi.findLivrables(10L)).thenReturn(List.of(new Livrable()));
        when(observations.findByStage(10L)).thenReturn(List.of(new Observation()));
        mvc.perform(get("/api/etudiant/stage"))
                .andExpect(jsonPath("$.etapes", hasSize(1)));
        for (String partie : List.of("avancements", "livrables", "observations")) {
            mvc.perform(get("/api/etudiant/" + partie))
                    .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        }
    }

    @Test
    void declareUnAvancement() throws Exception {
        connecter(etudiant);
        Avancement avancement = new Avancement();
        avancement.setId(50L);
        avancement.setDate(LocalDate.of(2026, 12, 28));
        avancement.setPourcentage(55);
        avancement.setEtape(etape);
        when(suivi.declarerAvancement(eq(1L), any(), eq(20L))).thenReturn(avancement);
        envoyer(post("/api/etudiant/avancements"), """
                {"description": "Diagrammes", "pourcentage": 55, "etapeId": 20}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value("2026-12-28"))
                .andExpect(jsonPath("$.etapeTitre").value("Conception"));
    }

    @Test
    void deposeUnLivrable() throws Exception {
        connecter(etudiant);
        Livrable livrable = new Livrable();
        livrable.setId(60L);
        when(suivi.deposerLivrable(eq(1L), any(), eq(null))).thenReturn(livrable);
        envoyer(post("/api/etudiant/livrables"), """
                {"titre": "Rapport", "lien": "https://example.com/rapport", "etapeId": null}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(60));
    }

    // --- Lecture d'un stage : l'administrateur, l'étudiant et son encadrant seulement ---

    @Test
    void unStageEstLuSeulementParLesPersonnesConcernees() throws Exception {
        when(stages.findById(10L)).thenReturn(stage);
        for (Utilisateur autorise : List.of(admin(), enseignant, etudiant)) {
            connecter(autorise);
            mvc.perform(get("/api/stages/10")).andExpect(status().isOk());
        }

        Etudiant autreEtudiant = new Etudiant();
        autreEtudiant.setId(8L);
        autreEtudiant.setRole(Role.ETUDIANT);
        Enseignant autreEnseignant = new Enseignant();
        autreEnseignant.setId(9L);
        autreEnseignant.setRole(Role.ENSEIGNANT);
        for (Utilisateur refuse : List.of(autreEtudiant, autreEnseignant)) {
            connecter(refuse);
            for (String url : List.of("/api/stages/10", "/api/stages/10/reunions", "/api/stages/10/observations")) {
                verifierErreur(mvc.perform(get(url)), 403, "ACCES_REFUSE", "Vous n'avez pas accès à ce stage");
            }
        }
        verifyNoInteractions(reunions, observations);

        // Sans encadrant affecté, aucun enseignant ne peut lire le stage.
        etudiant.setEncadrant(null);
        connecter(enseignant);
        mvc.perform(get("/api/stages/10")).andExpect(status().isForbidden());
    }

    // --- Erreurs métier ---

    @Test
    void chaqueExceptionMetierDonneSonStatutEtSonCode() throws Exception {
        connecter(etudiant);
        when(stages.findById(99L)).thenThrow(new RessourceIntrouvableException("Stage", 99L));
        verifierErreur(mvc.perform(get("/api/stages/99")), 404, "RESSOURCE_INTROUVABLE",
                "Stage introuvable (id = 99)");

        when(etapes.soumettre(20L, 1L)).thenThrow(new RegleMetierException("Étape déjà validée"));
        verifierErreur(mvc.perform(patch("/api/etapes/20/soumettre")),
                409, "REGLE_METIER", "Étape déjà validée");

        etudiant.setId(5L);
        when(etapes.soumettre(20L, 5L)).thenThrow(new AccesRefuseException("Ce stage n'est pas le vôtre"));
        verifierErreur(mvc.perform(patch("/api/etapes/20/soumettre")),
                403, "ACCES_REFUSE", "Ce stage n'est pas le vôtre");

        when(entreprises.create(any())).thenThrow(new DoublonException("Déjà utilisé"));
        verifierErreur(envoyer(post("/api/entreprises"), "{\"nom\": \"X\"}"), 409, "DOUBLON", "Déjà utilisé");
    }

    private void connecter(Utilisateur utilisateur) {
        when(utilisateurCourant.getUtilisateurCourant()).thenReturn(utilisateur);
    }

    private static Utilisateur admin() {
        Admin admin = new Admin();
        admin.setId(7L);
        admin.setRole(Role.ADMIN);
        return admin;
    }

    private static void verifierErreur(ResultActions reponse, int statut, String code, String message)
            throws Exception {
        reponse.andExpect(status().is(statut))
                .andExpect(jsonPath("$.status").value(statut))
                .andExpect(jsonPath("$.erreur").value(code))
                .andExpect(jsonPath("$.message").value(message));
    }

    private ResultActions envoyer(MockHttpServletRequestBuilder requete, String json) throws Exception {
        return mvc.perform(requete.contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
