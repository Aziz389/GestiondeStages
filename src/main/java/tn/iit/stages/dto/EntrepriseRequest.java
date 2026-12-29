package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Création ou modification d'une entreprise. */
public record EntrepriseRequest(
        @NotBlank(message = Messages.VIDE) @Size(max = 255, message = Messages.TROP_LONG) String nom,
        @Size(max = 255, message = Messages.TROP_LONG) String secteur,
        @Size(max = 255, message = Messages.TROP_LONG) String adresse,
        @Size(max = 255, message = Messages.TROP_LONG) String ville,
        @Email(message = Messages.EMAIL) @Size(max = 255, message = Messages.TROP_LONG) String email,
        @Size(max = 255, message = Messages.TROP_LONG) String telephone) {
}
