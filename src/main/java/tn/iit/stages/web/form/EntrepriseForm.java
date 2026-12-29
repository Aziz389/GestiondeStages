package tn.iit.stages.web.form;

import jakarta.validation.constraints.*;

public record EntrepriseForm(
    @NotBlank @Size(max = 100) String nom,
    @NotBlank @Size(max = 80) String secteur,
    @NotBlank @Size(max = 180) String adresse,
    @NotBlank @Size(max = 80) String ville,
    @NotBlank @Email @Size(max = 150) String email,
    @NotBlank @Size(max = 30)
    @Pattern(regexp = "[+]?[0-9() .-]*[0-9][0-9() .-]*", message = "Saisissez un numéro de téléphone valide.")
    String telephone
) {
    public EntrepriseForm {
        nom = nettoyer(nom);
        secteur = nettoyer(secteur);
        adresse = nettoyer(adresse);
        ville = nettoyer(ville);
        email = nettoyer(email);
        telephone = nettoyer(telephone);
    }

    private static String nettoyer(String texte) {
        return texte == null ? "" : texte.strip();
    }
}
