package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.EnseignantDTO;
import tn.iit.stages.entity.Enseignant;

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
}
