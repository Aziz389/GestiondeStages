package tn.iit.stages.api;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.repository.UtilisateurRepository;

/** La vraie connexion, sans simulation : filtres de sécurité, base H2 et session. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthRestControllerTest {

    private static final String EMAIL = "amine@auth.tn";
    private static final String MOT_DE_PASSE = "essai-de-test";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private PasswordEncoder encodeur;

    private Etudiant compte;

    @BeforeEach
    void preparer() {
        compte = new Etudiant();
        compte.setNom("Exemple");
        compte.setPrenom("Amine");
        compte.setEmail(EMAIL);
        compte.setMatricule("AUTH-1");
        compte.setMotDePasse(encodeur.encode(MOT_DE_PASSE));
        compte.setRole(Role.ETUDIANT);
        compte.setActif(true);
        utilisateurs.save(compte);
    }

    @Test
    void laConnexionOuvreUneSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String ancienId = session.getId();
        connecter(session, EMAIL, MOT_DE_PASSE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Amine"))
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
        assertNotEquals(ancienId, session.getId());

        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));
        mvc.perform(get("/api/enseignant/etudiants").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void unMauvaisMotDePasseOuUnCompteInactifEstRefuse() throws Exception {
        MockHttpSession session = new MockHttpSession();
        connecter(session, EMAIL, "mauvais")
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Email ou mot de passe incorrect")))
                .andExpect(jsonPath("$.erreur").value("IDENTIFIANTS_INVALIDES"));
        compte.setActif(false);
        utilisateurs.saveAndFlush(compte);
        connecter(session, EMAIL, MOT_DE_PASSE).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value("NON_CONNECTE"));
    }

    @Test
    void laDeconnexionFermeLaSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        connecter(session, EMAIL, MOT_DE_PASSE).andExpect(status().isOk());

        mvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        assertTrue(session.isInvalid());

        // Même session qu'avant : l'API ne la reconnaît plus.
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value("NON_CONNECTE"));
    }

    @Test
    void seDeconnecterSansEtreConnecteEstRefuse() throws Exception {
        mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value("NON_CONNECTE"));
    }

    @Test
    void lesChampsVidesSontSignales() throws Exception {
        connecter(new MockHttpSession(), "", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.email").value("ne doit pas être vide"))
                .andExpect(jsonPath("$.champs.motDePasse").value("ne doit pas être vide"));
    }

    private ResultActions connecter(MockHttpSession session, String email, String motDePasse) throws Exception {
        return mvc.perform(post("/api/auth/login").session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"" + email + "\", \"motDePasse\": \"" + motDePasse + "\"}"));
    }
}
