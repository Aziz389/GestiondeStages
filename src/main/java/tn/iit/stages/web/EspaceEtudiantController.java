package tn.iit.stages.web;

import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.web.form.*;

@Controller
@Profile("!maquette")
@RequestMapping("/etudiant")
public class EspaceEtudiantController {
    private final Annuaire annuaire;

    public EspaceEtudiantController(Annuaire annuaire) { this.annuaire = annuaire; }

    @ModelAttribute
    void contexte(@RequestParam(required = false) Long etudiantId, Model model) {
        var fiche = annuaire.etudiantConnecte(etudiantId);
        model.addAttribute("maquette", false);
        model.addAttribute("etudiant", fiche);
        annuaire.stageEtudiant(fiche.id()).ifPresent(s -> {
            model.addAttribute("stage", s);
            model.addAttribute("statut", AdminController.LIBELLES.get(s.statut()));
            model.addAttribute("modifiable", "EN_COURS".equals(s.statut()));
            model.addAttribute("suivi", annuaire.suivi(s.id()));
        });
    }

    @GetMapping
    String accueil() { return "etudiant/stage"; }

    @GetMapping("/observations")
    String observations(Model model) {
        return model.containsAttribute("stage") ? "etudiant/observations" : accueil();
    }

    private boolean actif(Model model) {
        return Boolean.TRUE.equals(model.getAttribute("modifiable"));
    }

    private String retour(Model model, RedirectAttributes flash, String message) {
        var fiche = (Annuaire.Fiche) model.getAttribute("etudiant");
        flash.addAttribute("etudiantId", fiche.id());
        flash.addFlashAttribute("succes", message);
        return "redirect:/etudiant";
    }

    @GetMapping("/avancements/new")
    String avancement(@ModelAttribute AvancementForm avancementForm, Model model) {
        return actif(model) ? "etudiant/avancement-form" : accueil();
    }

    @PostMapping("/avancements/new")
    String declarer(@Valid @ModelAttribute AvancementForm avancementForm, BindingResult erreurs,
                    Model model, RedirectAttributes flash) {
        if (!actif(model)) return accueil();
        var suivi = (Suivi) model.getAttribute("suivi");
        verifierEtape(avancementForm.etapeId(), suivi, erreurs);
        if (!erreurs.hasErrors() && !suivi.declarer(avancementForm))
            erreurs.rejectValue("pourcentage", "recul", "Le pourcentage ne peut pas diminuer.");
        if (erreurs.hasErrors()) return "etudiant/avancement-form";
        return retour(model, flash, "Avancement enregistré.");
    }

    @GetMapping("/livrables/new")
    String livrable(@ModelAttribute LivrableForm livrableForm, Model model) {
        return actif(model) ? "etudiant/livrable-form" : accueil();
    }

    @PostMapping("/livrables/new")
    String deposer(@Valid @ModelAttribute LivrableForm livrableForm, BindingResult erreurs,
                   Model model, RedirectAttributes flash) {
        if (!actif(model)) return accueil();
        var suivi = (Suivi) model.getAttribute("suivi");
        verifierEtape(livrableForm.etapeId(), suivi, erreurs);
        if (!erreurs.hasFieldErrors("lien") && !livrableForm.lienValide())
            erreurs.rejectValue("lien", "adresse", "Utilisez une adresse HTTP ou HTTPS valide.");
        if (erreurs.hasErrors()) return "etudiant/livrable-form";
        suivi.deposer(livrableForm);
        return retour(model, flash, "Livrable déposé.");
    }

    private void verifierEtape(Integer id, Suivi suivi, BindingResult erreurs) {
        if (id != null && (id < 1 || id > suivi.getEtapes().size()))
            erreurs.rejectValue("etapeId", "inconnue", "Choisissez une étape du stage.");
    }

    @PostMapping("/etapes/{ordre}/soumettre")
    String soumettre(@PathVariable int ordre, Model model, RedirectAttributes flash) {
        if (!actif(model)) return accueil();
        if (!((Suivi) model.getAttribute("suivi")).soumettre(ordre)) {
            model.addAttribute("erreur", "Cette étape ne peut pas être soumise actuellement.");
            return accueil();
        }
        return retour(model, flash, "Étape soumise à l’encadrant.");
    }
}
