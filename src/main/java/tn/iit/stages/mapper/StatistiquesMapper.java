package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.StatistiquesDTO;
import tn.iit.stages.service.Statistiques;

@Component
public class StatistiquesMapper {

    public StatistiquesDTO toDto(Statistiques statistiques) {
        return new StatistiquesDTO(
                statistiques.nbStages(),
                statistiques.stagesParStatut(),
                statistiques.stagesParEntreprise(),
                statistiques.nbEtudiantsNonAffectes(),
                statistiques.tauxEtapesValidees());
    }
}
