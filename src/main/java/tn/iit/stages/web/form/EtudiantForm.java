package tn.iit.stages.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EtudiantForm(
    @NotBlank @Size(max = 40) String matricule,
    @NotBlank @Size(max = 80) String prenom,
    @NotBlank @Size(max = 80) String nom,
    @NotBlank @Email @Size(max = 150) String email,
    @NotBlank @Size(max = 80) String filiere,
    @NotBlank @Size(max = 40) String niveau
) {
    public EtudiantForm {
        matricule = propre(matricule);
        prenom = propre(prenom);
        nom = propre(nom);
        email = propre(email);
        filiere = propre(filiere);
        niveau = propre(niveau);
    }

    private static String propre(String texte) {
        return texte == null ? "" : texte.strip();
    }
}
