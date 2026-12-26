package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.EntrepriseDTO;
import tn.iit.stages.entity.Entreprise;

@Component
public class EntrepriseMapper {

    public EntrepriseDTO toDto(Entreprise entreprise) {
        return new EntrepriseDTO(
                entreprise.getId(),
                entreprise.getNom(),
                entreprise.getSecteur(),
                entreprise.getAdresse(),
                entreprise.getVille(),
                entreprise.getEmail(),
                entreprise.getTelephone());
    }
}
