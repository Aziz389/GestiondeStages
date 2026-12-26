package tn.iit.stages.dto;

import tn.iit.stages.entity.Role;

/** Utilisateur connecté. Le mot de passe ne sort jamais de l'API. */
public record UtilisateurDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        Role role) {
}
