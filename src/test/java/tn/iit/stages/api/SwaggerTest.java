package tn.iit.stages.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtapeService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.ObservationService;
import tn.iit.stages.service.ReunionService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.StatistiqueService;
import tn.iit.stages.service.SuiviEtudiantService;

/**
 * La documentation de l'API se génère, avec les routes des contrôleurs REST.
 * Swagger crée tous les contrôleurs : sans l'issue #5, il faut simuler les services.
 */
@SpringBootTest
@MockitoBean(types = {
        EnseignantService.class, EntrepriseService.class, EtapeService.class,
        EtudiantService.class, ObservationService.class,
        ReunionService.class, StageService.class,
        StatistiqueService.class, SuiviEtudiantService.class })
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class SwaggerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void laDocumentationContientLesRoutes() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/etudiant/avancements'].post").exists())
                .andExpect(jsonPath("$.paths['/api/etapes/{id}/valider'].patch").exists());
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
    }
}
