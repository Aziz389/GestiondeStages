package tn.iit.stages.dto;

/** Étudiant vu par son encadrant, avec un résumé de son stage (null s'il n'en a pas). */
public record EtudiantSuiviDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        String matricule,
        String filiere,
        String niveau,
        StageDTO stage) {
}
