package tn.iit.stages.dto;

/** Entreprise d'accueil. */
public record EntrepriseDTO(
        Long id,
        String nom,
        String secteur,
        String adresse,
        String ville,
        String email,
        String telephone) {
}
