package tn.iit.stages.web;

import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoginControllerTests {
    @Autowired MockMvc mvc;

    @ParameterizedTest
    @CsvSource({"ADMIN,/admin", "ETUDIANT,/etudiant", "ENSEIGNANT,/enseignant"})
    void accueilConnecte(String role, String espace) throws Exception {
        mvc.perform(get("/").with(user("compte").roles(role)))
            .andExpect(redirectedUrl(espace));
    }

    @Test
    void accueilProvisoire() throws Exception {
        mvc.perform(get("/").accept("text/html"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Bienvenue sur le portail des stages")))
            .andExpect(content().string(containsString("href=\"/login\"")));
    }

    @Test
    void formulairePublic() throws Exception {
        mvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("login"))
            .andExpect(content().string(containsString("action=\"/login\"")))
            .andExpect(content().string(containsString("name=\"username\"")))
            .andExpect(content().string(containsString("name=\"password\"")))
            .andExpect(content().string(containsString("name=\"_csrf\"")))
            .andExpect(content().string(not(containsString("Déconnexion"))));
    }

    @ParameterizedTest
    @CsvSource({"error,mot de passe incorrect", "logout,Vous êtes déconnecté"})
    void messages(String parametre, String message) throws Exception {
        mvc.perform(get("/login").param(parametre, ""))
            .andExpect(content().string(containsString(message)));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN,/admin,/enseignant,/etudiant", "ENSEIGNANT,/enseignant,/admin,/etudiant",
                "ETUDIANT,/etudiant,/admin,/enseignant"})
    void menuParRole(String role, String visible, String masque1, String masque2) throws Exception {
        mvc.perform(get("/login").with(user("test").roles(role)))
            .andExpect(content().string(containsString("href=\"" + visible + "\"")))
            .andExpect(content().string(not(containsString("href=\"" + masque1 + "\""))))
            .andExpect(content().string(not(containsString("href=\"" + masque2 + "\""))));
    }

    @ParameterizedTest
    @CsvSource({"403,Accès refusé", "404,Page introuvable", "500,Erreur interne"})
    void erreurs(int code, String titre) throws Exception {
        mvc.perform(get("/error").accept("text/html")
                .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, code))
            .andExpect(status().is(code))
            .andExpect(content().string(containsString("<h1>" + titre + "</h1>")));
    }
}
