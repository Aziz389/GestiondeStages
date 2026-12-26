package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.EntrepriseDTO;
import tn.iit.stages.dto.EntrepriseRequest;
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

    public Entreprise toEntity(EntrepriseRequest requete) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(Textes.nettoyer(requete.nom()));
        entreprise.setSecteur(Textes.nettoyer(requete.secteur()));
        entreprise.setAdresse(Textes.nettoyer(requete.adresse()));
        entreprise.setVille(Textes.nettoyer(requete.ville()));
        entreprise.setEmail(Textes.nettoyer(requete.email()));
        entreprise.setTelephone(Textes.nettoyer(requete.telephone()));
        return entreprise;
    }
}
