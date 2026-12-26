package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.dto.EtudiantDTO;
import tn.iit.stages.dto.EtudiantSuiviDTO;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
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
}
