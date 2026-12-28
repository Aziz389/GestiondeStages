package tn.iit.stages.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.repository.*;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TestParcoursMvc {
    @Autowired MockMvc mvc;
    @Autowired EtudiantRepository etudiants;
    @Autowired EnseignantRepository enseignants;
    @Autowired EntrepriseRepository entreprises;
    @Autowired StageRepository stages;
    @Autowired jakarta.persistence.EntityManager em;

    private final org.springframework.test.web.servlet.request.RequestPostProcessor
        admin = user("admin").roles("ADMIN"),
        prof = user("prof@iit.tn").roles("ENSEIGNANT"),
        eleve = user("eleve@iit.tn").roles("ETUDIANT");

    @Test
    void accesEtValidation() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/etudiants").with(eleve)).andExpect(status().isForbidden());
        mvc.perform(get("/etudiant").with(prof)).andExpect(status().isForbidden());
        mvc.perform(get("/admin/stages/9999").with(admin)).andExpect(status().isNotFound());
        mvc.perform(post("/admin/etudiants/new").with(admin).with(csrf()))
            .andExpect(model().attributeHasFieldErrors("etudiantForm", "email", "matricule"));
        mvc.perform(post("/admin/stages/new").with(admin).with(csrf())
            .param("dateDebut","2027-02-01").param("dateFin","2027-01-01"))
            .andExpect(model().attributeHasFieldErrors("stageForm","dateFin"));
    }

    @Test
    void parcoursStage() throws Exception {
        mvc.perform(post("/admin/etudiants/new").with(admin).with(csrf())
            .param("nom","Ben Ali").param("prenom","Lina").param("email","eleve@iit.tn")
            .param("matricule","M123").param("filiere","Info").param("niveau","3"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/enseignants/new").with(admin).with(csrf())
            .param("nom","Martin").param("prenom","Nadia").param("email","prof@iit.tn")
            .param("grade","Prof").param("departement","Info").param("specialite","Java"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/entreprises/new").with(admin).with(csrf())
            .param("nom","Atlas").param("secteur","IT").param("adresse","Rue 1")
            .param("ville","Sfax").param("email","contact@atlas.tn").param("telephone","71234567"))
            .andExpect(status().is3xxRedirection());
        var e = etudiants.findAll().getFirst();
        var p = enseignants.findAll().getFirst();
        assertFalse(e.isActif());
        e.setActif(true);
        p.setActif(true);
        mvc.perform(post("/admin/etudiants/{id}/affecter",e.getId()).with(admin).with(csrf())
            .param("enseignantId",p.getId().toString())).andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/stages/new").with(admin).with(csrf())
            .param("etudiantId",e.getId().toString()).param("sujet","Portail RH")
            .param("entrepriseId",entreprises.findAll().getFirst().getId().toString())
            .param("dateDebut","2027-02-01").param("dateFin","2027-06-01"))
            .andExpect(status().is3xxRedirection());
        em.flush();
        em.clear();
        var s = stages.findAll().getFirst();
        assertEquals(4,s.getEtapes().size());
        for (String url : new String[]{"/admin","/admin/etudiants","/admin/enseignants","/admin/entreprises",
                "/admin/stages","/admin/stages/"+s.getId(),"/admin/etudiants/"+e.getId()+"/affecter"})
            mvc.perform(get(url).with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/etudiants/{id}/delete",e.getId()).with(admin))
            .andExpect(content().string(containsString("Suppression impossible")))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Confirmer la suppression"))));
        mvc.perform(post("/admin/etudiants/{id}/delete",e.getId()).with(csrf()).with(admin))
            .andExpect(flash().attributeExists("erreur"));
        mvc.perform(post("/admin/stages/{id}/demarrer",s.getId()).with(csrf()).with(admin))
            .andExpect(flash().attributeExists("succes"));
        mvc.perform(get("/etudiant").param("etudiantId","99999").with(eleve)).andExpect(status().isForbidden());
        for (String url : new String[]{"/etudiant","/etudiant/avancements/new","/etudiant/livrables/new"})
            mvc.perform(get(url).with(eleve)).andExpect(status().isOk());
        mvc.perform(post("/etudiant/avancements/new").with(eleve).with(csrf())
            .param("pourcentage","30").param("description","Analyse").param("etapeId","1"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/etudiant/livrables/new").with(eleve).with(csrf())
            .param("titre","Rapport").param("lien","https://example.org/rapport"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/etudiant/etapes/2/soumettre").with(eleve).with(csrf()))
            .andExpect(model().attributeExists("erreur"));
        mvc.perform(post("/etudiant/etapes/1/soumettre").with(eleve).with(csrf()))
            .andExpect(status().is3xxRedirection());
        String base = "/enseignant/stages/"+s.getId();
        mvc.perform(get("/enseignant").with(prof)).andExpect(status().isOk());
        mvc.perform(get(base).with(prof)).andExpect(content().string(containsString("Soumise")));
        mvc.perform(post(base+"/etapes/0").with(prof).with(csrf()).param("decision","valider"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post(base+"/reunions/new").with(prof).with(csrf()).param("lieu","Bureau")
            .param("ordreDuJour","Bilan").param("dateHeure","2027-03-01T10:00"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post(base+"/observations/new").with(prof).with(csrf())
            .param("type","OBSERVATION").param("contenu","Bon travail"))
            .andExpect(status().is3xxRedirection());
        em.flush();
        em.clear();
        mvc.perform(get("/etudiant/observations").with(eleve)).andExpect(content().string(containsString("Bon travail")));
        mvc.perform(get("/etudiant").with(eleve)).andExpect(content().string(containsString("Validée")))
            .andExpect(content().string(containsString("Rapport")));
        stages.findById(s.getId()).orElseThrow().setStatut(tn.iit.stages.entity.StatutStage.TERMINE);
        em.flush();
        em.clear();
        mvc.perform(get(base).with(prof))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Planifier une réunion"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Ajouter un message"))));
        for (String route : new String[]{"/reunions/new", "/observations/new"})
            mvc.perform(get(base + route).with(prof)).andExpect(view().name("enseignant/stage"))
                .andExpect(model().attributeExists("erreur"));
        mvc.perform(get("/etudiant").with(eleve))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("/etudiant/livrables/new"))));
    }
}
