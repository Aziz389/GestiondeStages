package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Création ou modification d'un enseignant. Mot de passe obligatoire à la création seulement. */
public record EnseignantRequest(
        @NotBlank(message = Messages.VIDE) @Size(max = 255, message = Messages.TROP_LONG) String nom,
        @NotBlank(message = Messages.VIDE) @Size(max = 255, message = Messages.TROP_LONG) String prenom,
        @NotBlank(message = Messages.VIDE) @Email(message = Messages.EMAIL)
        @Size(max = 255, message = Messages.TROP_LONG) String email,
        @NotBlank(message = Messages.VIDE, groups = Creation.class) String motDePasse,
        @Size(max = 255, message = Messages.TROP_LONG) String grade,
        @Size(max = 255, message = Messages.TROP_LONG) String departement,
        @Size(max = 255, message = Messages.TROP_LONG) String specialite) {
}
