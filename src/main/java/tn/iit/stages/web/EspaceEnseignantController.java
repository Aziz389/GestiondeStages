package tn.iit.stages.web;

import java.time.LocalDateTime;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.web.form.*;

@Controller
@Profile("!maquette")
@RequestMapping("/enseignant")
public class EspaceEnseignantController {
    public record RendezVous(Annuaire.VueStage stage, Suivi.Reunion reunion) {}
    private final Annuaire annuaire;
    public EspaceEnseignantController(Annuaire annuaire) { this.annuaire = annuaire; }

    @ModelAttribute
    void contexte(@RequestParam(required = false) Long enseignantId,
                  @PathVariable(required = false) Long stageId, Model model) {
        var prof = annuaire.profConnecte(enseignantId);
        model.addAttribute("maquette", false);
        model.addAttribute("libelles", AdminController.LIBELLES);
        model.addAttribute("prof", prof);
        if (stageId != null) {
            var stage = annuaire.stage(stageId);
            if (!prof.equals(stage.etudiant().prof())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            model.addAttribute("stage", stage);
            model.addAttribute("suivi", annuaire.suivi(stageId));
        }
    }

    @GetMapping
    String accueil(Model model) {
        var prof = (Annuaire.Prof) model.getAttribute("prof");
        if (prof == null) return "enseignant/dashboard";
        var etudiants = annuaire.encadres(prof.id());
        var stages = new LinkedHashMap<Long, Annuaire.VueStage>();
        var agenda = new ArrayList<RendezVous>();
        for (var s : annuaire.stagesProf(prof.id())) {
            if (!prof.equals(s.etudiant().prof())) continue;
            stages.put(s.etudiant().id(), s);
            for (var r : annuaire.suivi(s.id()).getReunions()) {
                if (r.statut().equals("Planifiée") && r.infos().dateHeure().isAfter(LocalDateTime.now()))
                    agenda.add(new RendezVous(s, r));
            }
        }
        agenda.sort(Comparator.comparing(a -> a.reunion().infos().dateHeure()));
        model.addAttribute("agenda", agenda);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("stages", stages);
        return "enseignant/dashboard";
    }

    @GetMapping("/stages/{stageId}")
    String detail() { return "enseignant/stage"; }

    private String retour(Model model, RedirectAttributes flash, String message) {
        var stage = (Annuaire.VueStage) model.getAttribute("stage");
        flash.addFlashAttribute("succes", message);
        flash.addAttribute("enseignantId", stage.etudiant().prof().id());
        return "redirect:/enseignant/stages/" + stage.id();
    }

    @PostMapping("/stages/{stageId}/etapes/{index}")
    String decision(@PathVariable long stageId, @PathVariable int index, @RequestParam String decision,
                    @RequestParam(defaultValue = "") String commentaire, Model model, RedirectAttributes flash) {
        if (!annuaire.suivi(stageId).decider(index, decision, commentaire)) {
            model.addAttribute("erreur", "Cette étape ne peut pas être traitée. Vérifiez son état.");
            return "enseignant/stage";
        }
        return retour(model, flash, "Décision enregistrée.");
    }

    @GetMapping({"/stages/{stageId}/reunions/new", "/stages/{stageId}/reunions/{rid}/edit"})
    String reunion(@PathVariable long stageId, @PathVariable(required = false) Long rid, Model model) {
        if (!modifiable(model)) return detail();
        model.addAttribute("rid", rid);
        model.addAttribute("reunionForm", rid == null ? new ReunionForm(null, "", "") : annuaire.suivi(stageId).planifiee(rid).infos());
        return "enseignant/reunion-form";
    }

    @PostMapping({"/stages/{stageId}/reunions/new", "/stages/{stageId}/reunions/{rid}/edit"})
    String enregistrer(@PathVariable long stageId, @PathVariable(required = false) Long rid,
                       @Valid @ModelAttribute ReunionForm reunionForm, BindingResult erreurs,
                       Model model, RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            model.addAttribute("rid", rid);
            return "enseignant/reunion-form";
        }
        annuaire.suivi(stageId).enregistrer(rid, reunionForm);
        return retour(model, flash, "Réunion enregistrée.");
    }

    @PostMapping("/stages/{stageId}/reunions/{rid}/annuler")
    String annuler(@PathVariable long stageId, @PathVariable long rid, Model model, RedirectAttributes flash) {
        annuaire.suivi(stageId).cloturer(rid, null);
        return retour(model, flash, "Réunion annulée.");
    }

    @PostMapping("/stages/{stageId}/reunions/{rid}/compte-rendu")
    String bilan(@PathVariable long stageId, @PathVariable long rid, @RequestParam String compteRendu,
                 Model model, RedirectAttributes flash) {
        if (compteRendu.isBlank() || compteRendu.length() > 3000) {
            model.addAttribute("erreur", "Le compte rendu doit contenir entre 1 et 3 000 caractères.");
            return "enseignant/stage";
        }
        annuaire.suivi(stageId).cloturer(rid, compteRendu);
        return retour(model, flash, "Compte rendu enregistré.");
    }

    @GetMapping("/stages/{stageId}/observations/new")
    String nouvelle(@ModelAttribute ObservationForm observationForm, Model model) {
        return modifiable(model) ? "enseignant/observation-form" : detail();
    }

    private boolean modifiable(Model model) {
        var stage = (Annuaire.VueStage) model.getAttribute("stage");
        if ("EN_COURS".equals(stage.statut())) return true;
        model.addAttribute("erreur", "Le suivi est en lecture seule pour ce stage.");
        return false;
    }

    @PostMapping("/stages/{stageId}/observations/new")
    String ajouter(@PathVariable long stageId, @Valid @ModelAttribute ObservationForm observationForm,
                   BindingResult erreurs, Model model, RedirectAttributes flash) {
        if (!erreurs.hasErrors() && !annuaire.suivi(stageId).ajouter(observationForm))
            erreurs.rejectValue("reunionId", "inconnue", "Réunion introuvable pour ce stage.");
        if (erreurs.hasErrors()) return "enseignant/observation-form";
        return retour(model, flash, "Message ajouté.");
    }
}
