package tn.iit.stages.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnseignantForm(
    @NotBlank @Size(max = 80) String prenom,
    @NotBlank @Size(max = 80) String nom,
    @NotBlank @Email @Size(max = 150) String email,
    @NotBlank @Size(max = 80) String grade,
    @NotBlank @Size(max = 80) String departement,
    @NotBlank @Size(max = 80) String specialite
) {
    public EnseignantForm {
        prenom = nettoyer(prenom);
        nom = nettoyer(nom);
        email = nettoyer(email);
        grade = nettoyer(grade);
        departement = nettoyer(departement);
        specialite = nettoyer(specialite);
    }

    private static String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.strip();
    }

    public String nomComplet() { return prenom + " " + nom; }
}
