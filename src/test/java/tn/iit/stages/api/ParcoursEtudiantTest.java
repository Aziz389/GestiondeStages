package tn.iit.stages.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;

/** De la connexion à la base, sans simulation : sécurité, contrôleurs, services et H2. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ParcoursEtudiantTest {

    private static final String MOT_DE_PASSE = "essai-de-test";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private EtudiantService etudiants;
    @Autowired
    private EnseignantService enseignants;
    @Autowired
    private EntrepriseService entreprises;
    @Autowired
    private StageService stages;
    @Autowired
    private EntityManager em;

    private Long stageDeLina;

    /** Lina a un stage en cours ; Sami est un autre étudiant. */
    @BeforeEach
    void preparer() {
        Long nadia = enseignants.create(compte(new Enseignant(), "nadia")).getId();
        Long lina = etudiants.create(etudiant("lina")).getId();
        etudiants.create(etudiant("sami"));
        etudiants.affecterEncadrant(lina, nadia); // obligatoire pour démarrer le stage

        Entreprise atlas = new Entreprise();
        atlas.setNom("Atlas");
        Stage stage = new Stage();
        stage.setSujet("Portail RH");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        stageDeLina = stages.create(stage, lina, entreprises.create(atlas).getId()).getId();
        stages.changerStatut(stageDeLina, StatutStage.EN_COURS);

        // Les requêtes relisent la base, comme dans la vraie application.
        em.flush();
        em.clear();
    }

    @Test
    void lAvancementEstEnregistrePuisNePeutPasBaisser() throws Exception {
        MockHttpSession lina = connecter("lina");

        declarer(lina, 40)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pourcentage").value(40));
        declarer(lina, 30)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erreur").value("REGLE_METIER"));

        // Le refus n'a rien enregistré.
        mvc.perform(get("/api/etudiant/avancements").session(lina))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].pourcentage").value(40));
    }

    @Test
    void unAutreEtudiantNePeutPasLireLeStage() throws Exception {
        mvc.perform(get("/api/stages/{id}", stageDeLina).session(connecter("lina")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Portail RH"));
        mvc.perform(get("/api/stages/{id}", stageDeLina).session(connecter("sami")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value("ACCES_REFUSE"));
    }

    private MockHttpSession connecter(String prenom) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/api/auth/login").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + email(prenom) + "\", \"motDePasse\": \"" + MOT_DE_PASSE + "\"}"))
                .andExpect(status().isOk());
        return session;
    }

    private ResultActions declarer(MockHttpSession session, int pourcentage) throws Exception {
        return mvc.perform(post("/api/etudiant/avancements").session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\": \"Maquettes terminées\", \"pourcentage\": " + pourcentage + "}"));
    }

    private static Etudiant etudiant(String prenom) {
        Etudiant etudiant = compte(new Etudiant(), prenom);
        etudiant.setMatricule("PARCOURS-" + prenom);
        return etudiant;
    }

    private static <T extends Utilisateur> T compte(T utilisateur, String prenom) {
        utilisateur.setNom("Exemple");
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email(prenom));
        utilisateur.setMotDePasse(MOT_DE_PASSE); // haché par le service
        return utilisateur;
    }

    private static String email(String prenom) {
        return prenom + "@parcours.tn";
    }
}
