package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.dto.EtudiantDTO;
import tn.iit.stages.dto.EtudiantRequest;
import tn.iit.stages.dto.EtudiantSuiviDTO;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;

@Component
@RequiredArgsConstructor
public class EtudiantMapper {

    private final StageMapper stageMapper;

    public EtudiantDTO toDto(Etudiant etudiant) {
        Enseignant encadrant = etudiant.getEncadrant();
        return new EtudiantDTO(
                etudiant.getId(),
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getEmail(),
                etudiant.isActif(),
                etudiant.getMatricule(),
                etudiant.getFiliere(),
                etudiant.getNiveau(),
                encadrant == null ? null : encadrant.getId(),
                UtilisateurMapper.nomComplet(encadrant));
    }

    /** Le stage est passé à part : l'entité Etudiant ne le connaît pas. Il peut être null. */
    public EtudiantSuiviDTO toSuiviDto(Etudiant etudiant, Stage stage) {
        return new EtudiantSuiviDTO(
                etudiant.getId(),
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getEmail(),
                etudiant.getMatricule(),
                etudiant.getFiliere(),
                etudiant.getNiveau(),
                stage == null ? null : stageMapper.toDto(stage));
    }

    /** Le mot de passe est transmis en clair au service, qui le hache. Le rôle ne vient jamais du client. */
    public Etudiant toEntity(EtudiantRequest requete) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(Textes.nettoyer(requete.nom()));
        etudiant.setPrenom(Textes.nettoyer(requete.prenom()));
        etudiant.setEmail(Textes.nettoyer(requete.email()));
        etudiant.setMotDePasse(requete.motDePasse());
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setMatricule(Textes.nettoyer(requete.matricule()));
        etudiant.setFiliere(Textes.nettoyer(requete.filiere()));
        etudiant.setNiveau(Textes.nettoyer(requete.niveau()));
        return etudiant;
    }
}
