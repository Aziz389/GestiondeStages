package tn.iit.stages.service;

import java.util.Map;

import tn.iit.stages.entity.StatutStage;

/**
 * Résultat de {@link StatistiqueService#getStatistiques()}.
 *
 * @param stagesParEntreprise nombre de stages par nom d'entreprise
 * @param tauxEtapesValidees  pourcentage d'étapes VALIDEE, entre 0 et 100 (0 s'il n'y a aucune étape)
 */
public record Statistiques(
        long nbStages,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParEntreprise,
        long nbEtudiantsNonAffectes,
        double tauxEtapesValidees) {
}
