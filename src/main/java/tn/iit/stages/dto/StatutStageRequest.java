package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;
import tn.iit.stages.entity.StatutStage;

/** Nouveau statut d'un stage. */
public record StatutStageRequest(
        @NotNull(message = Messages.OBLIGATOIRE) StatutStage statut) {
}
