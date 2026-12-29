package tn.iit.stages.dto;

import java.time.LocalDate;
import java.util.List;

import tn.iit.stages.entity.StatutStage;

/** Stage complet, avec ses étapes dans l'ordre. */
public record StageDetailDTO(
        Long id,
        String sujet,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        String tuteurEntreprise,
        StatutStage statut,
        Long etudiantId,
        String etudiantNom,
        Long entrepriseId,
        String entrepriseNom,
        String encadrantNom,
        List<EtapeDTO> etapes) {
}
