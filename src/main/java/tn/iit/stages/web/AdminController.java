package tn.iit.stages.web;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Profile("!maquette")
public class AdminController {
    public record Ligne(String etudiant, String entreprise, String sujet, String statut, String encadrant) {}

    static final Map<String, String> LIBELLES = Map.of(
        "EN_ATTENTE", "En attente", "EN_COURS", "En cours", "TERMINE", "Terminé",
        "VALIDE", "Validé", "ANNULE", "Annulé");

    @org.springframework.web.bind.annotation.ModelAttribute
    void verifierAcces() { annuaire.verifierAdmin(); }

    private final Annuaire annuaire;

    public AdminController(Annuaire annuaire) { this.annuaire = annuaire; }

    @GetMapping("/admin")
    public String dashboard(Model model,
            @RequestParam(defaultValue = "") String statut,
            @RequestParam(defaultValue = "") String entreprise,
            @RequestParam(defaultValue = "false") boolean sansEncadrant) {
        var stats = annuaire.statistiques();
        var stages = annuaire.stages().stream().map(s -> new Ligne(s.etudiant().nomComplet(),
            s.entreprise().nom(), s.infos().sujet(), s.statut(), s.etudiant().encadrant())).toList();
        var parStatut = new LinkedHashMap<String, Long>();
        for (String code : List.of("EN_COURS", "EN_ATTENTE", "TERMINE", "VALIDE", "ANNULE")) {
            parStatut.put(code, stats.map(v -> v.stagesParStatut().getOrDefault(
                    tn.iit.stages.entity.StatutStage.valueOf(code), 0L))
                    .orElseGet(() -> stages.stream().filter(s -> s.statut().equals(code)).count()));
        }
        var parEntreprise = stats.map(v -> v.stagesParEntreprise()).orElseGet(() ->
                stages.stream().collect(Collectors.groupingBy(
            Ligne::entreprise, LinkedHashMap::new, Collectors.counting())));
        var selection = stages.stream()
            .filter(s -> statut.isBlank() || s.statut().equals(statut))
            .filter(s -> entreprise.isBlank() || s.entreprise().equals(entreprise))
            .filter(s -> !sansEncadrant || s.encadrant() == null)
            .toList();

        model.addAttribute("nbStages", stats.map(v -> v.nbStages()).orElse((long) stages.size()));
        model.addAttribute("stagesParStatut", parStatut);
        model.addAttribute("stagesParEntreprise", parEntreprise);
        model.addAttribute("nbEtudiantsNonAffectes", stats.map(v -> v.nbEtudiantsNonAffectes())
                .orElseGet(() -> annuaire.tous().stream().filter(s -> s.encadrant() == null).count()));
        model.addAttribute("libelles", LIBELLES);
        model.addAttribute("stages", selection);
        model.addAttribute("statut", statut);
        model.addAttribute("entreprise", entreprise);
        model.addAttribute("sansEncadrant", sansEncadrant);
        model.addAttribute("maquette", false);
        return "admin/dashboard";
    }
}
