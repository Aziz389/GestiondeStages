package tn.iit.stages.web;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.iit.stages.entity.*;
import tn.iit.stages.web.form.*;

@Component
@Profile("!maquette")
@RequiredArgsConstructor
@Transactional
class ActionsSuivi {
    private final AccesMvc acces;
    private final ServicesSsr services;

    private Stage dossier(long id, Role role) {
        var s = services.stages().findById(id);
        Utilisateur u = role == Role.ETUDIANT ? s.getEtudiant() : s.getEtudiant().getEncadrant();
        if (u == null || !u.isActif() || !u.getId().equals(acces.verifier(role, null)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (s.getStatut() != StatutStage.EN_COURS)
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        return s;
    }

    private List<EtapeStage> etapes(Stage s) {
        return services.etapes(s).stream().sorted(Comparator.comparingInt(EtapeStage::getOrdre)).toList();
    }

    // Les formulaires SSR utilisent la position de l'étape à partir de 1.
    private EtapeStage etape(Stage s, Integer ordre) {
        if (ordre == null) return null;
        var liste = etapes(s);
        if (ordre < 1 || ordre > liste.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return liste.get(ordre - 1);
    }

    boolean declarer(long id, AvancementForm f) {
        var s = dossier(id, Role.ETUDIANT);
        var a = new Avancement();
        a.setPourcentage(f.pourcentage());
        a.setDescription(f.description());
        a.setEtape(etape(s, f.etapeId()));
        services.suivi().declarerAvancement(s.getEtudiant().getId(), a,
                a.getEtape() == null ? null : a.getEtape().getId());
        return true;
    }

    void deposer(long id, LivrableForm f) {
        var s = dossier(id, Role.ETUDIANT);
        var l = new Livrable();
        l.setTitre(f.titre());
        l.setLien(f.lien());
        l.setDescription(f.description());
        l.setEtape(etape(s, f.etapeId()));
        services.suivi().deposerLivrable(s.getEtudiant().getId(), l,
                l.getEtape() == null ? null : l.getEtape().getId());
    }

    private boolean accessible(List<EtapeStage> liste, int index) {
        return index >= 0 && index < liste.size()
            && liste.subList(0, index).stream().allMatch(e -> e.getStatut() == StatutEtape.VALIDEE);
    }

    boolean soumettre(long id, int ordre) {
        var s = dossier(id, Role.ETUDIANT);
        var liste = etapes(s);
        if (!accessible(liste, ordre - 1)) return false;
        var e = liste.get(ordre - 1);
        if (!Set.of(StatutEtape.A_FAIRE, StatutEtape.REJETEE, StatutEtape.EN_COURS).contains(e.getStatut())) return false;
        services.etapes().soumettre(e.getId(), s.getEtudiant().getId());
        return true;
    }

    boolean decider(long id, int index, String decision, String commentaire) {
        var s = dossier(id, Role.ENSEIGNANT);
        var liste = etapes(s);
        if (!accessible(liste, index) || liste.get(index).getStatut() != StatutEtape.SOUMISE
                || !Set.of("valider", "rejeter").contains(decision) || commentaire.length() > 1000) return false;
        var e = liste.get(index);
        boolean valide = decision.equals("valider");
        var profId = s.getEtudiant().getEncadrant().getId();
        if (valide) services.etapes().valider(e.getId(), profId, commentaire);
        else services.etapes().rejeter(e.getId(), profId, commentaire);
        return true;
    }

    private Reunion planifiee(Stage s, long rid) {
        var r = services.reunions(s).stream().filter(a -> a.getId() == rid).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (r.getStatut() != StatutReunion.PLANIFIEE) throw new ResponseStatusException(HttpStatus.CONFLICT);
        return r;
    }

    void enregistrer(long id, Long rid, ReunionForm f) {
        var s = dossier(id, Role.ENSEIGNANT);
        if (rid != null) planifiee(s, rid);
        var r = new Reunion();
        r.setDateHeure(f.dateHeure());
        r.setLieu(f.lieu());
        r.setOrdreDuJour(f.ordreDuJour());
        var profId = s.getEtudiant().getEncadrant().getId();
        if (rid == null) services.reunions().planifier(id, profId, r);
        else services.reunions().update(rid, profId, r);
    }

    void cloturer(long id, long rid, String bilan) {
        var s = dossier(id, Role.ENSEIGNANT);
        planifiee(s, rid);
        var profId = s.getEtudiant().getEncadrant().getId();
        if (bilan == null) services.reunions().annuler(rid, profId);
        else services.reunions().marquerEffectuee(rid, profId, bilan);
    }

    boolean ajouter(long id, ObservationForm f) {
        var s = dossier(id, Role.ENSEIGNANT);
        var n = new Observation();
        if (f.reunionId() != null) {
            var r = services.reunions(s).stream().filter(a -> a.getId().equals(f.reunionId())).findFirst();
            if (r.isEmpty()) return false;
            n.setReunion(r.get());
        }
        n.setAuteur(s.getEtudiant().getEncadrant());
        n.setType(TypeObservation.valueOf(f.type()));
        n.setContenu(f.contenu());
        services.observations().ajouter(id, n.getAuteur().getId(), n, f.reunionId());
        return true;
    }
}
