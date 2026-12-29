package tn.iit.stages.web;

import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.web.form.StageForm;
import tn.iit.stages.entity.StatutStage;

@Controller
@Profile("!maquette")
@RequestMapping("/admin/stages")
public class StagesController {
    @org.springframework.web.bind.annotation.ModelAttribute
    void verifierAcces() { annuaire.verifierAdmin(); }

    private final Annuaire annuaire;

    public StagesController(Annuaire annuaire) { this.annuaire = annuaire; }

    @ModelAttribute
    void contexte(Model model) {
        model.addAttribute("maquette", false);
        model.addAttribute("libelles", AdminController.LIBELLES);
    }

    @GetMapping
    String liste(@RequestParam(defaultValue = "") String statut,
                 @RequestParam(required = false) Long entrepriseId, Model model) {
        model.addAttribute("statut", statut);
        model.addAttribute("entrepriseId", entrepriseId);
        model.addAttribute("entreprises", annuaire.entreprises());
        model.addAttribute("stages", annuaire.stages().stream()
            .filter(s -> statut.isBlank() || s.statut().equals(statut))
            .filter(s -> entrepriseId == null || entrepriseId.equals(s.infos().entrepriseId()))
            .toList());
        return "admin/stages/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable long id, Model model) {
        model.addAttribute("stage", annuaire.stage(id));
        return "admin/stages/detail";
    }

    @PostMapping("/{id}/demarrer")
    String demarrer(@PathVariable long id, RedirectAttributes flash) {
        try {
            if (annuaire.demarrer(id)) flash.addFlashAttribute("succes", "Stage démarré.");
            else flash.addFlashAttribute("erreur", "Le stage doit être en attente avec un encadrant affecté.");
        } catch (DoublonException | RegleMetierException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/admin/stages/" + id;
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/statut")
    String statut(@PathVariable long id, @RequestParam StatutStage statut, RedirectAttributes flash) {
        try {
            if (annuaire.changerStatut(id, statut)) flash.addFlashAttribute("succes", "Statut mis à jour.");
            else flash.addFlashAttribute("erreur", "Ce changement de statut est impossible.");
        } catch (DoublonException | RegleMetierException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/admin/stages/" + id;
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/delete")
    String supprimer(@PathVariable long id, @RequestParam boolean confirmer, RedirectAttributes flash) {
        if (!confirmer) return "redirect:/admin/stages/" + id;
        try {
            annuaire.supprimerStage(id);
        } catch (DoublonException | RegleMetierException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/admin/stages/" + id;
        }
        flash.addFlashAttribute("succes", "Stage supprimé.");
        return "redirect:/admin/stages";
    }

    @GetMapping("/{id}/edit")
    String modifier(@PathVariable long id, Model model) {
        var stage = annuaire.stage(id);
        model.addAttribute("stageForm", stage.infos());
        return edition(stage, model);
    }

    private String edition(Annuaire.VueStage stage, Model model) {
        model.addAttribute("id", stage.id());
        model.addAttribute("etudiants", java.util.List.of(stage.etudiant()));
        model.addAttribute("entreprises", annuaire.entreprises());
        return "admin/stages/form";
    }

    @GetMapping("/new")
    String formulaire(@ModelAttribute StageForm stageForm, Model model) {
        model.addAttribute("etudiants", annuaire.disponibles());
        model.addAttribute("entreprises", annuaire.entreprises());
        return "admin/stages/form";
    }

    @PostMapping({"/new", "/{id}/edit"})
    String enregistrer(@PathVariable(value = "id", required = false) Long stageId, @Valid @ModelAttribute StageForm stageForm, BindingResult erreurs,
                 Model model, RedirectAttributes flash) {
        if (stageForm.dateDebut() != null && stageForm.dateFin() != null
                && !stageForm.dateFin().isAfter(stageForm.dateDebut())) {
            erreurs.rejectValue("dateFin", "periode", "La fin doit être postérieure au début.");
        }
        if (!erreurs.hasErrors()) {
            try {
                if (stageId == null) {
                    long id = annuaire.creerStage(stageForm);
                    flash.addFlashAttribute("succes", "Stage créé avec ses quatre étapes.");
                    return "redirect:/admin/stages/" + id;
                }
                annuaire.modifierStage(stageId, stageForm, erreurs);
                if (!erreurs.hasErrors()) {
                    flash.addFlashAttribute("succes", "Stage modifié.");
                    return "redirect:/admin/stages/" + stageId;
                }
            } catch (DoublonException | RegleMetierException ex) {
                erreurs.reject("metier", ex.getMessage());
            }
        }
        return stageId == null ? formulaire(stageForm, model) : edition(annuaire.stage(stageId), model);
    }
}
