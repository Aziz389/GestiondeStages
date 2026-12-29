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
        admin = user("admin@iit.tn").roles("ADMIN"),
        prof = user("prof@iit.tn").roles("ENSEIGNANT"),
        eleve = user("eleve@iit.tn").roles("ETUDIANT");

    @Autowired AdminRepository admins;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encodeur;
    private final String secret = java.util.UUID.randomUUID().toString();

    @org.junit.jupiter.api.BeforeEach
    void compteAdmin() {
        var a = new tn.iit.stages.entity.Admin();
        a.setNom("Test");
        a.setPrenom("Admin");
        a.setRole(tn.iit.stages.entity.Role.ADMIN);
        a.setEmail("admin@iit.tn");
        a.setMotDePasse(encodeur.encode(secret));
        admins.save(a);
    }

    @Test
    void accesEtValidation() throws Exception {
        mvc.perform(get("/admin")).andExpect(redirectedUrlPattern("**/login"));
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
    void sessionsEtFormulaires() throws Exception {
        for (String chemin : new String[]{"/admin","/admin/etudiants/new","/admin/enseignants/new",
                "/admin/entreprises/new","/admin/stages/new"}) {
            mvc.perform(get(chemin).with(admin)).andExpect(status().isOk());
        }
        mvc.perform(post("/admin/etudiants/new").with(admin).with(csrf())
                .param("motDePasse","court")).andExpect(model().hasErrors())
                .andExpect(content().string(containsString("8 caractères minimum")));
        mvc.perform(post("/admin/enseignants/new").with(admin))
                .andExpect(status().isForbidden());
        var session = (org.springframework.mock.web.MockHttpSession) mvc.perform(post("/login").with(csrf())
                .param("username","admin@iit.tn").param("password",secret))
                .andExpect(redirectedUrl("/admin")).andReturn().getRequest().getSession();
        mvc.perform(get("/admin").session(session)).andExpect(status().isOk());
        admins.findAll().getFirst().setActif(false);
        mvc.perform(get("/admin").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session).with(csrf())).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void parcoursStage() throws Exception {
        mvc.perform(post("/admin/etudiants/new").with(admin).with(csrf())
            .param("motDePasse",secret).param("nom","Ben Ali").param("prenom","Lina").param("email","eleve@iit.tn")
            .param("matricule","M123").param("filiere","Info").param("niveau","3"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/enseignants/new").with(admin).with(csrf())
            .param("motDePasse",secret).param("nom","Martin").param("prenom","Nadia").param("email","prof@iit.tn")
            .param("grade","Prof").param("departement","Info").param("specialite","Java"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/entreprises/new").with(admin).with(csrf())
            .param("nom","Atlas").param("secteur","IT").param("adresse","Rue 1")
            .param("ville","Sfax").param("email","contact@atlas.tn").param("telephone","71234567"))
            .andExpect(status().is3xxRedirection());
        var e = etudiants.findAll().getFirst();
        var p = enseignants.findAll().getFirst();
        assertTrue(e.isActif() && p.isActif());
        assertTrue(encodeur.matches(secret, e.getMotDePasse()));
        assertTrue(encodeur.matches(secret, p.getMotDePasse()));
        for (var compte : java.util.List.of(e, p)) {
            mvc.perform(post("/login").with(csrf()).param("username",compte.getEmail()).param("password",secret))
                .andExpect(redirectedUrl("/" + compte.getRole().name().toLowerCase(java.util.Locale.ROOT)));
        }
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
        String fiche = "/admin/stages/" + s.getId();
        mvc.perform(get(fiche+"/edit").with(admin)).andExpect(status().isOk())
            .andExpect(content().string(containsString("Portail RH")));
        mvc.perform(post(fiche+"/edit").with(admin).with(csrf())
            .param("etudiantId",e.getId().toString()).param("sujet","Projet modifié")
            .param("entrepriseId",s.getEntreprise().getId().toString())
            .param("dateDebut","2027-02-01").param("dateFin","2027-06-02"))
            .andExpect(redirectedUrl(fiche));
        mvc.perform(get(fiche).with(admin)).andExpect(content().string(containsString("Projet modifié")));
        mvc.perform(post(fiche+"/statut").with(admin).with(csrf()).param("statut","VALIDE"))
            .andExpect(flash().attributeExists("erreur"));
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
        mvc.perform(post(base+"/etapes/0").with(prof).with(csrf()).param("decision","rejeter")
            .param("commentaire","À préciser")).andExpect(flash().attributeExists("succes"));
        mvc.perform(get("/etudiant").with(eleve)).andExpect(content().string(containsString("À préciser")));
        mvc.perform(post("/etudiant/etapes/1/soumettre").with(eleve).with(csrf()))
            .andExpect(flash().attributeExists("succes"));
        mvc.perform(post(base+"/etapes/0").with(prof).with(csrf()).param("decision","valider"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post(base+"/reunions/new").with(prof).with(csrf()).param("lieu","Bureau")
            .param("ordreDuJour","Bilan").param("dateHeure","2027-03-01T10:00"))
            .andExpect(status().is3xxRedirection());
        em.flush();
        var reunion = s.getReunions().getFirst();
        String url = base + "/reunions/" + reunion.getId();
        mvc.perform(get(url+"/edit").with(prof)).andExpect(status().isOk());
        mvc.perform(post(url+"/edit").with(prof).with(csrf()).param("lieu","Salle 7")
            .param("ordreDuJour","Bilan").param("dateHeure","2027-03-02T10:00"))
            .andExpect(flash().attributeExists("succes"));
        mvc.perform(post(url+"/compte-rendu").with(prof).with(csrf()).param("compteRendu","Bilan positif"))
            .andExpect(flash().attributeExists("succes"));
        mvc.perform(post(base+"/reunions/new").with(prof).with(csrf()).param("lieu","Salle 2")
            .param("ordreDuJour","Discussion").param("dateHeure","2027-04-02T10:00"))
            .andExpect(flash().attributeExists("succes"));
        em.flush();
        mvc.perform(post(base+"/reunions/"+s.getReunions().getLast().getId()+"/annuler").with(prof).with(csrf()))
            .andExpect(flash().attributeExists("succes"));
        mvc.perform(post(base+"/observations/new").with(prof).with(csrf())
            .param("type","RECOMMANDATION").param("contenu","Compléter le dossier")
            .param("reunionId",reunion.getId().toString())).andExpect(flash().attributeExists("succes"));
        mvc.perform(post(base+"/observations/new").with(prof).with(csrf())
            .param("type","OBSERVATION").param("contenu","Bon travail"))
            .andExpect(status().is3xxRedirection());
        em.flush();
        em.clear();
        mvc.perform(get("/etudiant/observations").with(eleve)).andExpect(content().string(containsString("Bon travail")));
        mvc.perform(get("/etudiant").with(eleve)).andExpect(content().string(containsString("Validée")))
            .andExpect(content().string(containsString("Rapport")));
        for (int ordre = 2; ordre <= 4; ordre++) {
            mvc.perform(post("/etudiant/etapes/{ordre}/soumettre",ordre).with(eleve).with(csrf()))
                .andExpect(flash().attributeExists("succes"));
            mvc.perform(post(base+"/etapes/{index}",ordre-1).with(prof).with(csrf()).param("decision","valider"))
                .andExpect(flash().attributeExists("succes"));
        }
        assertEquals(tn.iit.stages.entity.StatutStage.TERMINE, stages.findById(s.getId()).orElseThrow().getStatut());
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
        mvc.perform(post(fiche+"/statut").with(admin).with(csrf()).param("statut","VALIDE"))
            .andExpect(flash().attributeExists("succes"));
        mvc.perform(post(fiche+"/delete").with(admin).with(csrf()).param("confirmer","false"))
            .andExpect(redirectedUrl(fiche));
        assertTrue(stages.existsById(s.getId()));
        mvc.perform(post(fiche+"/delete").with(admin).with(csrf()).param("confirmer","true"))
            .andExpect(redirectedUrl("/admin/stages"));
        em.flush();
        em.clear();
        assertFalse(stages.existsById(s.getId()));
        mvc.perform(get("/etudiant").with(eleve)).andExpect(content().string(containsString("Aucun stage")));
        mvc.perform(post("/admin/stages/new").with(admin).with(csrf())
            .param("etudiantId",e.getId().toString()).param("sujet","Second stage")
            .param("entrepriseId",entreprises.findAll().getFirst().getId().toString())
            .param("dateDebut","2027-02-01").param("dateFin","2027-06-01"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/stages/{id}/statut",stages.findAll().getFirst().getId())
            .with(admin).with(csrf()).param("statut","ANNULE")).andExpect(flash().attributeExists("succes"));
        mvc.perform(get("/etudiant").with(eleve)).andExpect(content().string(containsString("Annulé")));
    }
}
