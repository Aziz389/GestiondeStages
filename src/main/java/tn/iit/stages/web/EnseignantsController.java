package tn.iit.stages.web;

import java.util.Locale;
import java.text.Normalizer;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.web.form.EnseignantForm;

@Controller
@Profile("!maquette")
@RequestMapping("/admin/enseignants")
public class EnseignantsController {
    private static final String LISTE = "redirect:/admin/enseignants";
    @org.springframework.web.bind.annotation.ModelAttribute
    void verifierAcces() { annuaire.verifierAdmin(); }

    private final Annuaire annuaire;

    public EnseignantsController(Annuaire annuaire) { this.annuaire = annuaire; }

    @ModelAttribute("maquette")
    boolean maquette() { return false; }

    private static String normaliser(String texte) {
        return Normalizer.normalize(texte.strip(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    @GetMapping
    String liste(@RequestParam(defaultValue = "") String q, Model model) {
        String recherche = normaliser(q);
        var liste = annuaire.enseignants().stream().filter(prof -> {
            var f = prof.infos();
            return normaliser(String.join(" ", f.nomComplet(), f.email(), f.grade(), f.departement(), f.specialite()))
                .contains(recherche);
        }).toList();
        model.addAttribute("enseignants", liste);
        model.addAttribute("q", q);
        return "admin/enseignants/list";
    }

    @GetMapping({"/new", "/{id}/edit"})
    String formulaire(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("enseignantForm", id == null ? new EnseignantForm("", "", "", "", "", "")
            : annuaire.enseignant(id).infos());
        return "admin/enseignants/form";
    }

    @PostMapping({"/new", "/{id}/edit"})
    String enregistrer(@PathVariable(required = false) Long id, @Valid @ModelAttribute EnseignantForm enseignantForm,
                       BindingResult erreurs, @RequestParam(defaultValue = "") String motDePasse,
                       Model model, RedirectAttributes flash) {
        if (id == null && (motDePasse.isBlank() || motDePasse.length() < 8
                || motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)) {
            erreurs.reject("motDePasse", "Choisissez un mot de passe de 8 caractères minimum et 72 octets maximum.");
        }
        try {
            if (!erreurs.hasErrors()) annuaire.sauverEnseignant(id, enseignantForm, motDePasse);
        } catch (DoublonException | RegleMetierException ex) {
            erreurs.reject("metier", ex.getMessage());
        }
        if (erreurs.hasErrors()) {
            model.addAttribute("id", id);
            return "admin/enseignants/form";
        }
        flash.addFlashAttribute("succes", id == null ? "Enseignant ajouté." : "Fiche mise à jour.");
        return LISTE;
    }

    @GetMapping("/{id}/delete")
    String confirmation(@PathVariable long id, Model model) {
        model.addAttribute("enseignant", annuaire.enseignant(id));
        model.addAttribute("etudiants", annuaire.encadres(id));
        return "admin/enseignants/delete";
    }

    @PostMapping("/{id}/delete")
    String supprimer(@PathVariable long id, RedirectAttributes flash) {
        try {
            if (!annuaire.supprimerEnseignant(id)) {
                flash.addFlashAttribute("erreur", "Réaffectez les étudiants avant de supprimer cet enseignant.");
                return LISTE;
            }
        } catch (DoublonException | RegleMetierException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return LISTE;
        }
        flash.addFlashAttribute("succes", "Enseignant supprimé.");
        return LISTE;
    }
}
