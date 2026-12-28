package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;

class PersonnesRepositoryTest extends RepositoryTestBase {

    @Autowired
    private UtilisateurRepository utilisateurs;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private EnseignantRepository enseignants;

    @Autowired
    private EntrepriseRepository entreprises;

    @Test
    void trouveUnUtilisateurParEmail() {
        Enseignant prof = enseignant("prof", "Informatique");

        assertThat(utilisateurs.findByEmail("prof@test.tn")).contains(prof);
        assertThat(utilisateurs.findByEmail("inconnu@test.tn")).isEmpty();
    }

    @Test
    void trouveLesEtudiantsDUnEncadrantEtLesNonAffectes() {
        Enseignant prof = enseignant("prof", "Informatique");
        Enseignant autre = enseignant("autre", "Informatique");
        Etudiant affecte = etudiant("affecte", prof);
        etudiant("ailleurs", autre);
        Etudiant libre = etudiant("libre", null);

        assertThat(etudiants.findByEncadrantId(prof.getId())).containsExactly(affecte);
        assertThat(etudiants.findByEncadrantIsNull()).containsExactly(libre);
    }

    @Test
    void indiqueSiUnMatriculeExiste() {
        etudiant("ali", null);

        assertThat(etudiants.existsByMatricule("MAT-ali")).isTrue();
        assertThat(etudiants.existsByMatricule("MAT-zzz")).isFalse();
    }

    @Test
    void trouveLesEnseignantsDUnDepartement() {
        Enseignant info = enseignant("info", "Informatique");
        enseignant("meca", "Mécanique");

        assertThat(enseignants.findByDepartement("Informatique")).containsExactly(info);
    }

    @Test
    void chercheUneEntrepriseParUnePartieDuNomSansTenirCompteDeLaCasse() {
        var technova = entreprise("TechNova");
        entreprise("BioLab");

        assertThat(entreprises.findByNomContainingIgnoreCase("nov")).containsExactly(technova);
        assertThat(entreprises.findByNomContainingIgnoreCase("TECH")).containsExactly(technova);
    }
}
