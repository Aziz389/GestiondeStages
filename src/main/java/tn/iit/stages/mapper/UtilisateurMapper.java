package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.UtilisateurDTO;
import tn.iit.stages.entity.Utilisateur;

@Component
public class UtilisateurMapper {

    public UtilisateurDTO toDto(Utilisateur utilisateur) {
        return new UtilisateurDTO(
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getRole());
    }

    /** « Prénom Nom », ou null si l'utilisateur est absent (étudiant sans encadrant). */
    static String nomComplet(Utilisateur utilisateur) {
        return utilisateur == null ? null : utilisateur.getPrenom() + " " + utilisateur.getNom();
    }
}
