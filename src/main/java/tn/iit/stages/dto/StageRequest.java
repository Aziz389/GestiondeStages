package tn.iit.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Création ou modification d'un stage. L'étudiant et l'entreprise sont choisis à la création :
 * StageService.update ne les reçoit pas. L'ordre des dates est vérifié par le service (règle 3).
 */
public record StageRequest(
        @NotBlank(message = Messages.VIDE) @Size(max = 255, message = Messages.TROP_LONG) String sujet,
        @Size(max = 2000, message = Messages.TROP_LONG) String description,
        @NotNull(message = Messages.OBLIGATOIRE) LocalDate dateDebut,
        @NotNull(message = Messages.OBLIGATOIRE) LocalDate dateFin,
        @Size(max = 255, message = Messages.TROP_LONG) String tuteurEntreprise,
        @NotNull(message = Messages.OBLIGATOIRE, groups = Creation.class) Long etudiantId,
        @NotNull(message = Messages.OBLIGATOIRE, groups = Creation.class) Long entrepriseId) {
}
