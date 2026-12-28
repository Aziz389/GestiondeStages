package tn.iit.stages.dto;

/** Enseignant encadrant. */
public record EnseignantDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        boolean actif,
        String grade,
        String departement,
        String specialite) {
}
