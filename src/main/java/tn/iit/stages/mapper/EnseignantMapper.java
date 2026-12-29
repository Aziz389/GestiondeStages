package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.EnseignantDTO;
import tn.iit.stages.dto.EnseignantRequest;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Role;

@Component
public class EnseignantMapper {

    public EnseignantDTO toDto(Enseignant enseignant) {
        return new EnseignantDTO(
                enseignant.getId(),
                enseignant.getNom(),
                enseignant.getPrenom(),
                enseignant.getEmail(),
                enseignant.isActif(),
                enseignant.getGrade(),
                enseignant.getDepartement(),
                enseignant.getSpecialite());
    }

    /** Le mot de passe est transmis en clair au service, qui le hache. Le rôle ne vient jamais du client. */
    public Enseignant toEntity(EnseignantRequest requete) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(Textes.nettoyer(requete.nom()));
        enseignant.setPrenom(Textes.nettoyer(requete.prenom()));
        enseignant.setEmail(Textes.nettoyer(requete.email()));
        enseignant.setMotDePasse(requete.motDePasse());
        enseignant.setRole(Role.ENSEIGNANT);
        enseignant.setGrade(Textes.nettoyer(requete.grade()));
        enseignant.setDepartement(Textes.nettoyer(requete.departement()));
        enseignant.setSpecialite(Textes.nettoyer(requete.specialite()));
        return enseignant;
    }
}
