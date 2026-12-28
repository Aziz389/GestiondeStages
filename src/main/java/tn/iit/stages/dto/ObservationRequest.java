package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.entity.TypeObservation;

/** Observation à ajouter. L'auteur n'y est pas : c'est l'enseignant connecté. */
public record ObservationRequest(
        @NotNull(message = Messages.OBLIGATOIRE) TypeObservation type,
        @NotBlank(message = Messages.VIDE) @Size(max = 2000, message = Messages.TROP_LONG) String contenu,
        Long reunionId) {
}
