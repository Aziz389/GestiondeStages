package tn.iit.stages.web;

import java.time.LocalDate;
import java.util.*;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.iit.stages.entity.*;
import tn.iit.stages.web.form.*;

public class Suivi {
    public record Etape(String titre, String statut, String commentaire) {}
    public record Reunion(long id, ReunionForm infos, String statut, String compteRendu) {}
    public record Note(String auteur, LocalDate date, ObservationForm infos) {}
    public record Progression(LocalDate date, int pourcentage, String description, String etape) {}
    public record Depot(String titre, String description, String lien, String etape, LocalDate dateDepot) {}

    private final long stageId;
    private final ActionsSuivi actions;
    @Getter private final List<Etape> etapes;
    @Getter private final List<Reunion> reunions;
    @Getter private final List<Note> notes;
    @Getter private final List<Progression> avancements;
    @Getter private final List<Depot> livrables;

    private static String titre(EtapeStage e) { return e == null ? "Stage" : e.getTitre(); }

    Suivi(Stage s, ActionsSuivi actions, ServicesSsr services) {
        this.actions = actions;
        stageId = s.getId();
        etapes = services.etapes(s).stream().sorted(Comparator.comparingInt(EtapeStage::getOrdre))
            .map(e -> new Etape(e.getTitre(), switch (e.getStatut()) {
                case A_FAIRE -> "À faire";
                case EN_COURS -> "En cours";
                case SOUMISE -> "Soumise";
                case VALIDEE -> "Validée";
                case REJETEE -> "Rejetée";
            }, Objects.toString(e.getCommentaireValidation(), ""))).toList();
        reunions = services.reunions(s).stream().map(r -> new Reunion(r.getId(),
            new ReunionForm(r.getDateHeure(), r.getLieu(), r.getOrdreDuJour()), switch (r.getStatut()) {
                case PLANIFIEE -> "Planifiée";
                case EFFECTUEE -> "Effectuée";
                case ANNULEE -> "Annulée";
            }, r.getCompteRendu())).sorted(Comparator.comparing(r -> r.infos().dateHeure())).toList();
        notes = services.observations(s).stream().sorted(Comparator.comparing(Observation::getId).reversed())
            .map(n -> new Note(n.getAuteur().getPrenom() + " " + n.getAuteur().getNom(), n.getDate(),
                new ObservationForm(n.getType().name(), n.getContenu(),
                    n.getReunion() == null ? null : n.getReunion().getId()))).toList();
        avancements = services.avancements(s).stream().sorted(Comparator.comparing(Avancement::getId).reversed())
            .map(a -> new Progression(a.getDate(), a.getPourcentage(), a.getDescription(), titre(a.getEtape()))).toList();
        livrables = services.livrables(s).stream().sorted(Comparator.comparing(Livrable::getId).reversed())
            .map(l -> new Depot(l.getTitre(), l.getDescription(),
                new LivrableForm(l.getTitre(), l.getLien(), l.getDescription(), null).lienValide() ? l.getLien() : null,
                titre(l.getEtape()), l.getDateDepot())).toList();
    }

    public int getPourcentage() { return avancements.stream().mapToInt(Progression::pourcentage).max().orElse(0); }

    Reunion planifiee(long id) {
        var r = reunions.stream().filter(a -> a.id() == id).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!r.statut().equals("Planifiée")) throw new ResponseStatusException(HttpStatus.CONFLICT);
        return r;
    }

    boolean declarer(AvancementForm f) { return actions.declarer(stageId, f); }
    void deposer(LivrableForm f) { actions.deposer(stageId, f); }
    boolean soumettre(int ordre) { return actions.soumettre(stageId, ordre); }
    boolean decider(int index, String decision, String commentaire) {
        return actions.decider(stageId, index, decision, commentaire);
    }
    void enregistrer(Long id, ReunionForm f) { actions.enregistrer(stageId, id, f); }
    void cloturer(long id, String bilan) { actions.cloturer(stageId, id, bilan); }
    boolean ajouter(ObservationForm f) { return actions.ajouter(stageId, f); }
}
