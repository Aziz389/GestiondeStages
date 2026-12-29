package tn.iit.stages.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.WebInvocationPrivilegeEvaluator;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import tn.iit.stages.entity.Admin;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityConfigTest {

    private static final String MOT_DE_PASSE = "essai-de-test";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private PasswordEncoder encodeur;
    @Autowired
    private WebInvocationPrivilegeEvaluator acces;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private SecurityContextRepository contextes;
    @Autowired
    private ErreursSecuriteApi erreursApi;
    @Autowired
    private ObjectMapper json;

    @BeforeEach
    void comptes() {
        enregistrer(new Admin(), "admin@securite.tn", Role.ADMIN, true);
        enregistrer(new Enseignant(), "prof@securite.tn", Role.ENSEIGNANT, true);
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule("SEC-1");
        enregistrer(etudiant, "etudiant@securite.tn", Role.ETUDIANT, true);
        enregistrer(new Enseignant(), "inactif@securite.tn", Role.ENSEIGNANT, false);
    }

    // --- Connexion par formulaire ---

    @ParameterizedTest
    @CsvSource({"admin,/admin", "prof,/enseignant", "etudiant,/etudiant"})
    void chaqueRoleArriveDansSonEspace(String compte, String espace) throws Exception {
        mvc.perform(formLogin().user(compte + "@securite.tn").password(MOT_DE_PASSE))
                .andExpect(redirectedUrl(espace))
                .andExpect(authenticated().withUsername(compte + "@securite.tn"));
    }

    @ParameterizedTest
    @CsvSource({"admin,mauvais", "inconnu," + MOT_DE_PASSE, "inactif," + MOT_DE_PASSE})
    void laConnexionEstRefusee(String compte, String motDePasse) throws Exception {
        mvc.perform(formLogin().user(compte + "@securite.tn").password(motDePasse))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @ParameterizedTest
    @CsvSource({"prof", "PROF", "prof@securite.tn"})
    void onSeConnecteAvecLIdentifiantOuLEmail(String saisie) throws Exception {
        mvc.perform(formLogin().user(saisie).password(MOT_DE_PASSE))
                .andExpect(redirectedUrl("/enseignant"))
                .andExpect(authenticated().withUsername("prof@securite.tn"));
    }

    @Test
    void unIdentifiantPartageDemandeLEmailComplet() throws Exception {
        enregistrer(new Enseignant(), "prof@ailleurs.tn", Role.ENSEIGNANT, true);

        mvc.perform(formLogin().user("prof").password(MOT_DE_PASSE)).andExpect(unauthenticated());
        mvc.perform(formLogin().user("prof@ailleurs.tn").password(MOT_DE_PASSE)).andExpect(authenticated());
    }

    @ParameterizedTest
    @CsvSource({"pro", "pr%", "pro_", "inactif"})
    void unIdentifiantIncompletOuInactifEstRefuse(String saisie) throws Exception {
        mvc.perform(formLogin().user(saisie).password(MOT_DE_PASSE)).andExpect(unauthenticated());
    }

    @Test
    void leFormulaireExigeLeJetonCsrf() throws Exception {
        mvc.perform(post("/login").param("username", "admin@securite.tn").param("password", MOT_DE_PASSE))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());
    }

    @Test
    void laDeconnexionRamenALaPageDeConnexion() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout")).andExpect(unauthenticated());
    }

    // --- Règles d'accès par rôle ---

    /** autorises : les rôles acceptés, TOUS (rôles connectés) ou PUBLIC (même sans connexion). */
    @ParameterizedTest(name = "{0} {1} : {2}")
    @CsvSource({
        "GET,    /,                               PUBLIC",
        "GET,    /login,                          PUBLIC",
        "GET,    /error,                          PUBLIC",
        "GET,    /css/stages.css,                 PUBLIC",
        "GET,    /v3/api-docs,                    PUBLIC",
        "GET,    /swagger-ui/index.html,          PUBLIC",
        "GET,    /autre-page,                     TOUS",
        "GET,    /admin,                          ADMIN",
        "POST,   /admin/stages/new,               ADMIN",
        "GET,    /enseignant,                     ENSEIGNANT",
        "POST,   /enseignant/stages/1/etapes/0,   ENSEIGNANT",
        "GET,    /etudiant,                       ETUDIANT",
        "POST,   /etudiant/livrables/new,         ETUDIANT",
        "POST,   /api/auth/login,                 PUBLIC",
        "GET,    /api/auth/me,                    TOUS",
        "GET,    /api/etudiants,                  ADMIN",
        "PUT,    /api/etudiants/1/encadrant/2,    ADMIN",
        "DELETE, /api/enseignants/1,              ADMIN",
        "POST,   /api/entreprises,                ADMIN",
        "GET,    /api/statistiques,               ADMIN",
        "GET,    /api/stages,                     ADMIN",
        "POST,   /api/stages,                     ADMIN",
        "GET,    /api/stages/1,                   TOUS",
        "PUT,    /api/stages/1,                   ADMIN",
        "DELETE, /api/stages/1,                   ADMIN",
        "PATCH,  /api/stages/1/statut,            ADMIN",
        "GET,    /api/stages/1/reunions,          ENSEIGNANT ETUDIANT",
        "POST,   /api/stages/1/reunions,          ENSEIGNANT",
        "GET,    /api/stages/1/observations,      ENSEIGNANT ETUDIANT",
        "POST,   /api/stages/1/observations,      ENSEIGNANT",
        "PUT,    /api/reunions/1,                 ENSEIGNANT",
        "PATCH,  /api/reunions/1/effectuee,       ENSEIGNANT",
        "PATCH,  /api/reunions/1/annuler,         ENSEIGNANT",
        "PATCH,  /api/etapes/1/valider,           ENSEIGNANT",
        "PATCH,  /api/etapes/1/rejeter,           ENSEIGNANT",
        "PATCH,  /api/etapes/1/soumettre,         ETUDIANT",
        "GET,    /api/enseignant/etudiants,       ENSEIGNANT",
        "GET,    /api/etudiant/stage,             ETUDIANT",
        "POST,   /api/etudiant/avancements,       ETUDIANT",
        "POST,   /api/etudiant/livrables,         ETUDIANT",
        "GET,    /api/etudiant/observations,      ETUDIANT",
    })
    void accesParRole(String methode, String url, String autorises) {
        boolean ouvert = autorises.equals("PUBLIC");
        List<String> attendus = ouvert || autorises.equals("TOUS")
                ? Arrays.stream(Role.values()).map(Role::name).toList()
                : List.of(autorises.split(" "));
        List<String> obtenus = Arrays.stream(Role.values()).map(Role::name)
                .filter(role -> acces.isAllowed("", url, methode, connecte(role))).toList();

        assertEquals(attendus, obtenus);
        assertEquals(ouvert, acces.isAllowed("", url, methode, anonyme()), "accès sans connexion");
    }

    // --- Forme des refus : redirection pour les pages, JSON pour l'API ---

    @Test
    void unePageRedirigeVersLaConnexion() throws Exception {
        mvc.perform(get("/admin")).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void unePageDUnAutreRoleEstInterdite() throws Exception {
        mvc.perform(get("/admin").with(user("x").roles("ETUDIANT"))).andExpect(status().isForbidden());
    }

    @Test
    void lApiRepond401EnJson() throws Exception {
        mvc.perform(get("/api/etudiants").accept("text/html"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erreur").value("NON_CONNECTE"))
                .andExpect(jsonPath("$.message").value("Vous devez être connecté"))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.champs").isEmpty());
    }

    @Test
    void lApiRepond403EnJson() throws Exception {
        mvc.perform(post("/api/etudiants").with(user("x").roles("ETUDIANT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value("ACCES_REFUSE"));
    }

    // --- Connexion par l'API : ce que fera POST /api/auth/login ---

    @Test
    void uneConnexionParLApiEstGardeeEnSession() throws Exception {
        Authentication connecte = authenticationManager.authenticate(identifiants("prof@securite.tn", MOT_DE_PASSE));
        MockHttpServletRequest requete = new MockHttpServletRequest();
        contextes.saveContext(new SecurityContextImpl(connecte), requete, new MockHttpServletResponse());

        mvc.perform(get("/api/route-inexistante").session((MockHttpSession) requete.getSession()))
                .andExpect(status().isNotFound())
                .andExpect(authenticated().withUsername("prof@securite.tn").withRoles("ENSEIGNANT"));
    }

    @Test
    void lesIdentifiantsRefusesOntTousLaMemeReponse() throws Exception {
        for (AuthenticationException refus : List.of(new BadCredentialsException("x"), new DisabledException("x"))) {
            MockHttpServletResponse reponse = new MockHttpServletResponse();
            erreursApi.commence(new MockHttpServletRequest(), reponse, refus);

            assertEquals(401, reponse.getStatus());
            assertEquals("IDENTIFIANTS_INVALIDES", json.readTree(reponse.getContentAsString()).get("erreur").asText());
        }
    }

    private static Authentication identifiants(String email, String motDePasse) {
        return UsernamePasswordAuthenticationToken.unauthenticated(email, motDePasse);
    }

    private static Authentication connecte(String role) {
        return UsernamePasswordAuthenticationToken.authenticated("x", null,
                AuthorityUtils.createAuthorityList("ROLE_" + role));
    }

    private static Authentication anonyme() {
        return new AnonymousAuthenticationToken("cle", "anonyme",
                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
    }

    private void enregistrer(Utilisateur compte, String email, Role role, boolean actif) {
        compte.setNom("Test");
        compte.setPrenom("Compte");
        compte.setEmail(email);
        compte.setMotDePasse(encodeur.encode(MOT_DE_PASSE));
        compte.setRole(role);
        compte.setActif(actif);
        utilisateurs.save(compte);
    }
}
