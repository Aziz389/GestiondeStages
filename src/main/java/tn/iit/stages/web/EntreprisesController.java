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
import tn.iit.stages.web.form.EntrepriseForm;

@Controller
@Profile("!maquette")
@RequestMapping("/admin/entreprises")
public class EntreprisesController {
    private static final String LISTE = "redirect:/admin/entreprises";
    @org.springframework.web.bind.annotation.ModelAttribute
    void verifierAcces() { annuaire.verifierAdmin(); }

    private final Annuaire annuaire;

    public EntreprisesController(Annuaire annuaire) { this.annuaire = annuaire; }

    @ModelAttribute("maquette")
    boolean maquette() { return false; }

    private static String normaliser(String texte) {
        return Normalizer.normalize(texte.strip(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    @GetMapping
    String liste(@RequestParam(defaultValue = "") String q, Model model) {
        String recherche = normaliser(q);
        var liste = annuaire.entreprises().stream().filter(fiche -> {
            var f = fiche.infos();
            return normaliser(String.join(" ", f.nom(), f.email(), f.ville(), f.secteur(), f.adresse(), f.telephone()))
                .contains(recherche);
        }).toList();
        model.addAttribute("entreprises", liste);
        model.addAttribute("q", q);
        return "admin/entreprises/list";
    }

    @GetMapping({"/new", "/{id}/edit"})
    String formulaire(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("entrepriseForm", id == null ? new EntrepriseForm("", "", "", "", "", "")
            : annuaire.entreprise(id).infos());
        return "admin/entreprises/form";
    }

    @PostMapping({"/new", "/{id}/edit"})
    String enregistrer(@PathVariable(required = false) Long id, @Valid @ModelAttribute EntrepriseForm entrepriseForm,
                       BindingResult erreurs, Model model, RedirectAttributes flash) {
        try {
            if (!erreurs.hasErrors()) annuaire.sauverEntreprise(id, entrepriseForm);
        } catch (DoublonException | RegleMetierException ex) {
            erreurs.reject("metier", ex.getMessage());
        }
        if (erreurs.hasErrors()) {
            model.addAttribute("id", id);
            return "admin/entreprises/form";
        }
        flash.addFlashAttribute("succes", id == null ? "Entreprise ajoutée." : "Fiche mise à jour.");
        return LISTE;
    }

    @GetMapping("/{id}/delete")
    String confirmation(@PathVariable long id, Model model) {
        model.addAttribute("entreprise", annuaire.entreprise(id));
        model.addAttribute("stages", annuaire.stagesEntreprise(id));
        return "admin/entreprises/delete";
    }

    @PostMapping("/{id}/delete")
    String supprimer(@PathVariable long id, RedirectAttributes flash) {
        try {
            if (!annuaire.supprimerEntreprise(id)) {
                flash.addFlashAttribute("erreur", "Cette entreprise possède des stages et ne peut pas être supprimée.");
                return LISTE;
            }
        } catch (DoublonException | RegleMetierException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return LISTE;
        }
        flash.addFlashAttribute("succes", "Entreprise supprimée.");
        return LISTE;
    }
}
