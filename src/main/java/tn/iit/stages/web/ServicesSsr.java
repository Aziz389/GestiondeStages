package tn.iit.stages.web;

import java.util.List;
import org.springframework.stereotype.Component;
import tn.iit.stages.entity.*;
import tn.iit.stages.service.*;

@Component
record ServicesSsr(
        EtudiantService etudiants,
        EnseignantService enseignants,
        EntrepriseService entreprises,
        StageService stages,
        StatistiqueService statistiques,
        EtapeService etapes,
        SuiviEtudiantService suivi,
        ReunionService reunions,
        ObservationService observations) {

    List<EtapeStage> etapes(Stage s) {
        return etapes.findByStage(s.getId());
    }

    List<Reunion> reunions(Stage s) {
        return reunions.findByStage(s.getId());
    }

    List<Observation> observations(Stage s) {
        return observations.findByStage(s.getId());
    }

    List<Avancement> avancements(Stage s) {
        return suivi.findAvancements(s.getId());
    }

    List<Livrable> livrables(Stage s) {
        return suivi.findLivrables(s.getId());
    }
}
