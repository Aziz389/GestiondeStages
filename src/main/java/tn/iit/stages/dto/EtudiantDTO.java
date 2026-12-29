package tn.iit.stages.dto;

/** Étudiant ; les champs encadrant sont null tant qu'il n'est pas affecté. */
public record EtudiantDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        boolean actif,
        String matricule,
        String filiere,
        String niveau,
        Long encadrantId,
        String encadrantNom) {
}
