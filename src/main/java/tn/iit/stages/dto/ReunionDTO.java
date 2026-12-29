package tn.iit.stages.dto;

import java.time.LocalDateTime;

import tn.iit.stages.entity.StatutReunion;

/** Réunion de suivi. */
public record ReunionDTO(
        Long id,
        LocalDateTime dateHeure,
        String lieu,
        String ordreDuJour,
        String compteRendu,
        StatutReunion statut) {
}
