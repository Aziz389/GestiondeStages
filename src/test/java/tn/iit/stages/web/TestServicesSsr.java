package tn.iit.stages.web;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.service.*;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TestServicesSsr {
    @Autowired MockMvc mvc;
    @Autowired jakarta.persistence.EntityManager em;
    @MockitoBean UtilisateurCourantService courant;
    @MockitoBean EtudiantService etudiants;
    @MockitoBean EnseignantService enseignants;
    @MockitoBean EntrepriseService entreprises;
    @MockitoBean StageService stages;
    @MockitoBean StatistiqueService statistiques;
    @MockitoBean EtapeService etapes;
    @MockitoBean SuiviEtudiantService suivi;
    @MockitoBean ReunionService reunions;
    @MockitoBean ObservationService observations;

    private final Etudiant eleve = new Etudiant();
    private final Enseignant prof = new Enseignant();
    private final Stage stage = new Stage();
    private final EtapeStage etape = new EtapeStage();

    @BeforeEach
    void donnees() {
        var admin = new Admin();
        admin.setId(1L);
        admin.setRole(Role.ADMIN);
        when(courant.getUtilisateurCourant()).thenReturn(admin);
        prof.setId(2L);
        prof.setRole(Role.ENSEIGNANT);
        prof.setPrenom("Nadia");
        eleve.setId(3L);
        eleve.setRole(Role.ETUDIANT);
        eleve.setPrenom("Lina");
        eleve.setEncadrant(prof);
        var societe = new Entreprise();
        societe.setId(4L);
        societe.setNom("Exemple");
        stage.setId(5L);
        stage.setEtudiant(eleve);
        stage.setEntreprise(societe);
        stage.setSujet("Architecture");
        stage.setStatut(StatutStage.EN_COURS);
        stage.setDateDebut(LocalDate.now());
        stage.setDateFin(LocalDate.now().plusMonths(3));
        etape.setId(87L);
        etape.setTitre("Conception");
        etape.setOrdre(1);
        when(etapes.findByStage(5L)).thenReturn(List.of(etape));
        when(etudiants.findById(3L)).thenReturn(eleve);
        when(enseignants.findById(2L)).thenReturn(prof);
        when(stages.findById(5L)).thenReturn(stage);
        when(stages.findByEtudiant(3L)).thenReturn(stage);
    }

    @Test
    void administration() throws Exception {
        var admin = user("admin").roles("ADMIN");
        when(statistiques.getStatistiques()).thenReturn(new Statistiques(12L,
            Map.of(StatutStage.EN_COURS, 2L), Map.of("Exemple", 2L), 1L, 25.0));
        mvc.perform(get("/admin").with(admin)).andExpect(model().attribute("nbStages",12L));
        verify(statistiques).getStatistiques();
        when(enseignants.findAll()).thenReturn(List.of(prof));
        mvc.perform(post("/admin/etudiants/3/affecter").with(admin).with(csrf()).param("enseignantId","2"))
            .andExpect(status().is3xxRedirection());
        verify(etudiants).affecterEncadrant(3L,2L);
        mvc.perform(get("/admin/entreprises").with(admin)).andExpect(status().isOk());
        verify(entreprises).findAll();
        String secret = java.util.UUID.randomUUID().toString();
        mvc.perform(post("/admin/enseignants/new").with(admin).with(csrf()).param("motDePasse",secret)
            .param("prenom","Paul").param("nom","Test").param("email","prof@example.org")
            .param("grade","Prof").param("departement","IT").param("specialite","Java"))
            .andExpect(status().is3xxRedirection());
        verify(enseignants).create(argThat(e -> secret.equals(e.getMotDePasse())));
        when(stages.create(any(),eq(3L),eq(4L))).thenReturn(stage);
        mvc.perform(post("/admin/stages/new").with(admin).with(csrf()).param("etudiantId","3")
            .param("entrepriseId","4").param("sujet","Sujet").param("dateDebut","2027-01-01")
            .param("dateFin","2027-04-01")).andExpect(redirectedUrl("/admin/stages/5"));
        verify(stages).create(any(),eq(3L),eq(4L));
    }

    @Test
    void etudiantEtIdentifiants() throws Exception {
        var auth = user("eleve").roles("ETUDIANT");
        when(courant.getUtilisateurCourant()).thenReturn(eleve);
        mvc.perform(post("/etudiant/avancements/new").with(auth).with(csrf()).param("pourcentage","30")
            .param("description","Analyse").param("etapeId","1")).andExpect(status().is3xxRedirection());
        verify(suivi).declarerAvancement(eq(3L),any(),eq(87L));
        mvc.perform(post("/etudiant/livrables/new").with(auth).with(csrf()).param("titre","Plan")
            .param("lien","https://example.org/plan")).andExpect(status().is3xxRedirection());
        verify(suivi).deposerLivrable(eq(3L),any(),isNull());
        mvc.perform(post("/etudiant/etapes/1/soumettre").with(auth).with(csrf())).andExpect(status().is3xxRedirection());
        verify(etapes).soumettre(87L,3L);
        assertEquals(StatutEtape.A_FAIRE,etape.getStatut());
        mvc.perform(get("/etudiant").param("etudiantId","9").with(auth)).andExpect(status().isForbidden());
        when(stages.findByEtudiant(3L)).thenThrow(new RessourceIntrouvableException("Sans stage"));
        mvc.perform(get("/etudiant").with(auth)).andExpect(content().string(containsString("Aucun stage")));
    }

    @Test
    void enseignantEtSuivi() throws Exception {
        var auth = user("prof").roles("ENSEIGNANT");
        when(courant.getUtilisateurCourant()).thenReturn(prof);
        etape.setStatut(StatutEtape.SOUMISE);
        String base = "/enseignant/stages/5";
        mvc.perform(post(base+"/etapes/0").with(auth).with(csrf()).param("decision","valider"))
            .andExpect(status().is3xxRedirection());
        verify(etapes).valider(87L,2L,"");
        mvc.perform(post(base+"/reunions/new").with(auth).with(csrf()).param("dateHeure","2027-04-01T12:00")
            .param("lieu","Salle").param("ordreDuJour","Bilan")).andExpect(status().is3xxRedirection());
        verify(reunions).planifier(eq(5L),eq(2L),any());
        mvc.perform(post(base+"/observations/new").with(auth).with(csrf()).param("type","OBSERVATION")
            .param("contenu","Bilan")).andExpect(status().is3xxRedirection());
        verify(observations).ajouter(eq(5L),eq(2L),any(),isNull());
    }

    @Test
    void protectionsAvantDelegation() throws Exception {
        var admin = user("admin").roles("ADMIN");
        when(stages.findAll()).thenReturn(List.of(stage));
        mvc.perform(post("/admin/etudiants/3/delete").with(admin).with(csrf()))
            .andExpect(flash().attributeExists("erreur"));
        verify(etudiants, never()).delete(anyLong());
        when(courant.getUtilisateurCourant()).thenReturn(eleve);
        var autre = new Etudiant();
        autre.setId(99L);
        stage.setEtudiant(autre);
        mvc.perform(get("/etudiant").with(user("eleve").roles("ETUDIANT")))
            .andExpect(status().isForbidden());
        verifyNoInteractions(suivi);
    }

    @Test
    void doublonEntrepriseConserveLesChamps() throws Exception {
        when(entreprises.create(any())).thenThrow(new DoublonException("Adresse déjà utilisée"));
        mvc.perform(post("/admin/entreprises/new").with(user("admin").roles("ADMIN")).with(csrf())
                .param("nom", "Exemple").param("secteur", "Informatique")
                .param("adresse", "1 rue des Lilas").param("ville", "Sfax")
                .param("email", "contact@example.org").param("telephone", "12345678"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/entreprises/form"))
            .andExpect(content().string(containsString("Adresse déjà utilisée")))
            .andExpect(content().string(containsString("value=\"contact@example.org\"")));
        verify(entreprises).create(any());
    }

    @Test
    void refusDuServiceSansNouvelleTentative() throws Exception {
        var auth = user("admin").roles("ADMIN");
        long avant = em.createQuery("select count(s) from Stage s", Long.class).getSingleResult();
        when(stages.create(any(),eq(3L),eq(4L))).thenThrow(new RegleMetierException("Étudiant indisponible"));
        mvc.perform(post("/admin/stages/new").with(auth).with(csrf()).param("etudiantId","3")
            .param("entrepriseId","4").param("sujet","Sujet").param("dateDebut","2027-01-01")
            .param("dateFin","2027-04-01")).andExpect(status().isOk())
            .andExpect(view().name("admin/stages/form"))
            .andExpect(content().string(containsString("value=\"Sujet\"")))
            .andExpect(content().string(containsString("Étudiant indisponible")));
        assertEquals(avant,em.createQuery("select count(s) from Stage s", Long.class).getSingleResult());
        when(stages.findById(99L)).thenThrow(new RessourceIntrouvableException("Absent"));
        mvc.perform(get("/admin/stages/99").with(auth)).andExpect(status().isNotFound());
        when(stages.findById(7L)).thenThrow(new AccesRefuseException("Interdit"));
        mvc.perform(get("/admin/stages/7").with(auth)).andExpect(status().isForbidden());
    }
}
