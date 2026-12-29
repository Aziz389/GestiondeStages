package tn.iit.stages.dto;

import jakarta.validation.constraints.Size;

/** Commentaire de l'encadrant quand il valide ou rejette une étape. */
public record DecisionEtapeRequest(
        @Size(max = 2000, message = Messages.TROP_LONG) String commentaire) {
}
