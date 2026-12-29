package tn.iit.stages.web;

import java.text.Normalizer;
import java.util.*;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.web.form.EtudiantForm;

@Controller
@Profile("!maquette")
@RequestMapping("/admin/etudiants")
public class EtudiantsController {
    private static final String LISTE = "redirect:/admin/etudiants";

    @org.springframework.web.bind.annotation.ModelAttribute
    void verifierAcces() { annuaire.verifierAdmin(); }

    private final Annuaire annuaire;

    public EtudiantsController(Annuaire annuaire) { this.annuaire = annuaire; }

    private static String normaliser(String valeur) {
        return Normalizer.normalize(valeur.strip(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    @ModelAttribute("maquette")
    boolean maquette() { return false; }

    @GetMapping
    String liste(@RequestParam(defaultValue = "") String q,
                 @RequestParam(defaultValue = "false") boolean sansEncadrant, Model model) {
        String terme = normaliser(q);
        var resultat = annuaire.tous().stream()
            .filter(f -> !sansEncadrant || f.encadrant() == null)
            .filter(f -> normaliser(f.nomComplet() + " " + f.infos().matricule() + " " + f.infos().email())
                .contains(terme)).toList();
        model.addAttribute("etudiants", resultat);
        model.addAttribute("q", q);
        model.addAttribute("sansEncadrant", sansEncadrant);
        return "admin/etudiants/list";
    }

    @GetMapping({"/new", "/{id}/edit"})
    String formulaire(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("etudiantForm", id == null ? new EtudiantForm("", "", "", "", "", "") : annuaire.lire(id).infos());
        return "admin/etudiants/form";
    }

    @PostMapping({"/new", "/{id}/edit"})
    String sauvegarder(@PathVariable(required = false) Long id, @Valid @ModelAttribute EtudiantForm etudiantForm,
                       BindingResult erreurs, @RequestParam(defaultValue = "") String motDePasse,
                       Model model, RedirectAttributes flash) {
        if (id == null && (motDePasse.isBlank() || motDePasse.length() < 8
                || motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)) {
            erreurs.reject("motDePasse", "Choisissez un mot de passe de 8 caractères minimum et 72 octets maximum.");
        }
        try {
            if (!erreurs.hasErrors()) annuaire.enregistrer(id, etudiantForm, motDePasse);
        } catch (DoublonException | RegleMetierException ex) {
            erreurs.reject("metier", ex.getMessage());
        }
        if (erreurs.hasErrors()) {
            model.addAttribute("id", id);
            return "admin/etudiants/form";
        }
        flash.addFlashAttribute("succes", id == null ? "Étudiant ajouté." : "Fiche mise à jour.");
        return LISTE;
    }

    @GetMapping("/{id}/affecter")
    String affectation(@PathVariable long id, Model model) {
        model.addAttribute("etudiant", annuaire.lire(id));
        model.addAttribute("enseignants", annuaire.enseignants());
        return "admin/etudiants/affecter";
    }

    @PostMapping("/{id}/affecter")
    String affecter(@PathVariable long id, @RequestParam(required = false) Long enseignantId,
                    Model model, RedirectAttributes flash) {
        if (enseignantId == null || annuaire.enseignants().stream().noneMatch(p -> p.id() == enseignantId)) {
            model.addAttribute("erreur", "Choisissez un encadrant de la liste.");
            return affectation(id, model);
        }
        try {
            annuaire.affecter(id, enseignantId);
        } catch (DoublonException | RegleMetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("selection", enseignantId);
            return affectation(id, model);
        }
        flash.addFlashAttribute("succes", "Encadrant affecté.");
        return LISTE;
    }

    @GetMapping("/{id}/delete")
    String confirmation(@PathVariable long id, Model model) {
        model.addAttribute("etudiant", annuaire.lire(id));
        model.addAttribute("stageLie", annuaire.stageEtudiant(id) != null);
        return "admin/etudiants/delete";
    }

    @PostMapping("/{id}/delete")
    String supprimer(@PathVariable long id, RedirectAttributes flash) {
        try {
            if (!annuaire.supprimer(id)) {
                flash.addFlashAttribute("erreur", "Cet étudiant a un stage et ne peut pas être supprimé.");
                return LISTE;
            }
        } catch (DoublonException | RegleMetierException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return LISTE;
        }
        flash.addFlashAttribute("succes", "Étudiant supprimé.");
        return LISTE;
    }
}
