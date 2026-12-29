package tn.iit.stages.api;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.iit.stages.dto.LivrableRequest;
import tn.iit.stages.dto.ObservationRequest;

/** Un petit contrôleur de test provoque chaque erreur ; la sécurité n'est pas l'objet du test. */
@WebMvcTest(GestionErreursApiTest.ControleurDeTest.class)
@Import(GestionErreursApiTest.ControleurDeTest.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class GestionErreursApiTest {

    @Autowired
    private MockMvc mvc;

    @RestController
    static class ControleurDeTest {

        @PostMapping("/test/livrables")
        void livrable(@Valid @RequestBody LivrableRequest requete) {
        }

        @PostMapping("/test/observations")
        void observation(@Valid @RequestBody ObservationRequest requete) {
        }

        @GetMapping("/test/stages/{id}")
        void stage(@PathVariable Long id, @RequestParam Long etudiantId) {
        }
    }

    @Test
    void uneRequeteCorrectePasse() throws Exception {
        envoyer("/test/livrables", """
                {"titre": "Rapport", "lien": "https://example.com/rapport"}""")
                .andExpect(status().isOk());
    }

    @Test
    void lesErreursDeValidationSontDonneesParChamp() throws Exception {
        envoyer("/test/livrables", """
                {"titre": "", "lien": "ftp://example.com"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erreur").value("VALIDATION"))
                .andExpect(jsonPath("$.message").value("Certains champs sont invalides"))
                .andExpect(jsonPath("$.champs.titre").value("ne doit pas être vide"))
                .andExpect(jsonPath("$.champs.lien").value("doit être une adresse http:// ou https:// valide"));
    }

    @Test
    void unChampVideDonneLErreurLaPlusUtile() throws Exception {
        envoyer("/test/livrables", """
                {"titre": "Rapport", "lien": "   "}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.lien").value("ne doit pas être vide"));
    }

    @Test
    void uneValeurInconnueEstSignaleeSurSonChamp() throws Exception {
        envoyer("/test/observations", """
                {"type": "AUTRE", "contenu": "Texte"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("VALIDATION"))
                .andExpect(jsonPath("$.champs.type").value("a une valeur invalide"));
    }

    @Test
    void unJsonMalEcritEstSignale() throws Exception {
        envoyer("/test/livrables", "{\"titre\": ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("REQUETE_ILLISIBLE"))
                .andExpect(jsonPath("$.champs").value(anEmptyMap()));
    }

    @Test
    void unParametreInvalideOuManquantEstSignale() throws Exception {
        mvc.perform(get("/test/stages/abc").param("etudiantId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("PARAMETRE_INVALIDE"))
                .andExpect(jsonPath("$.message").value("Le paramètre « id » est invalide"));
        mvc.perform(get("/test/stages/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("PARAMETRE_MANQUANT"));
    }

    private ResultActions envoyer(String adresse, String json) throws Exception {
        return mvc.perform(post(adresse).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
