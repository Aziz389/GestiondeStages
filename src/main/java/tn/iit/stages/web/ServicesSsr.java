package tn.iit.stages.web;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import tn.iit.stages.entity.*;
import tn.iit.stages.service.*;

/** Chaque contrat peut être livré séparément. Seule l'absence de bean autorise le chemin JPA. */
@Component
record ServicesSsr(
        Optional<EtudiantService> etudiants,
        Optional<EnseignantService> enseignants,
        Optional<EntrepriseService> entreprises,
        Optional<StageService> stages,
        Optional<StatistiqueService> statistiques,
        Optional<EtapeService> etapes,
        Optional<SuiviEtudiantService> suivi,
        Optional<ReunionService> reunions,
        Optional<ObservationService> observations) {

    List<EtapeStage> etapes(Stage s) {
        return etapes.map(service -> service.findByStage(s.getId())).orElseGet(s::getEtapes);
    }

    List<Reunion> reunions(Stage s) {
        return reunions.map(service -> service.findByStage(s.getId())).orElseGet(s::getReunions);
    }

    List<Observation> observations(Stage s) {
        return observations.map(service -> service.findByStage(s.getId())).orElseGet(s::getObservations);
    }

    List<Avancement> avancements(Stage s) {
        return suivi.map(service -> service.findAvancements(s.getId())).orElseGet(s::getAvancements);
    }

    List<Livrable> livrables(Stage s) {
        return suivi.map(service -> service.findLivrables(s.getId())).orElseGet(s::getLivrables);
    }
}
