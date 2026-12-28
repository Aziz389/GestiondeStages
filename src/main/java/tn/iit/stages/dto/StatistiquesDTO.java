package tn.iit.stages.dto;

import java.util.Map;

import tn.iit.stages.entity.StatutStage;

/** Chiffres du tableau de bord. tauxEtapesValidees est un pourcentage, entre 0 et 100. */
public record StatistiquesDTO(
        long nbStages,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParEntreprise,
        long nbEtudiantsNonAffectes,
        double tauxEtapesValidees) {
}
