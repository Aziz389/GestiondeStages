package tn.iit.stages.dto;

import jakarta.validation.constraints.Size;

/** Compte rendu d'une réunion effectuée. */
public record CompteRenduRequest(
        @Size(max = 4000, message = Messages.TROP_LONG) String compteRendu) {
}
