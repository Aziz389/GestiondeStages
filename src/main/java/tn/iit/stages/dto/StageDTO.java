package tn.iit.stages.dto;

import java.time.LocalDate;

import tn.iit.stages.entity.StatutStage;

/** Résumé d'un stage, pour les listes. */
public record StageDTO(
        Long id,
        String sujet,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutStage statut,
        Long etudiantId,
        String etudiantNom,
        Long entrepriseId,
        String entrepriseNom,
        String encadrantNom) {
}
