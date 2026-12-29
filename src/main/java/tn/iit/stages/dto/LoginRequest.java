package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;

/** Identifiants de connexion. */
public record LoginRequest(
        @NotBlank(message = Messages.VIDE) String email,
        @NotBlank(message = Messages.VIDE) String motDePasse) {
}
