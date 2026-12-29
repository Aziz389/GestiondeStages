package tn.iit.stages.api;

import java.util.Objects;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.UtilisateurCourantService;

/**
 * Qui est connecté, et quels stages il peut lire.
 * SecurityConfig vérifie le rôle ; ici on vérifie que le stage est bien le sien.
 * Pour les modifications, ce sont les services qui vérifient, à partir de monId().
 */
@Lazy // provisoire, voir package-info
@Component
@RequiredArgsConstructor
class Acces {

    private final UtilisateurCourantService utilisateurCourant;
    private final StageService stageService;

    /** Lu dans la session, jamais dans la requête : on ne peut pas se faire passer pour un autre. */
    Long monId() {
        return utilisateurCourant.getUtilisateurCourant().getId();
    }

    /**
     * Donne le stage si l'utilisateur connecté est l'administrateur, l'étudiant ou son encadrant.
     *
     * @throws AccesRefuseException pour tous les autres
     */
    Stage stageLisible(Long stageId) {
        Utilisateur moi = utilisateurCourant.getUtilisateurCourant();
        Stage stage = stageService.findById(stageId);
        Etudiant etudiant = stage.getEtudiant();
        Enseignant encadrant = etudiant.getEncadrant();
        boolean autorise = switch (moi.getRole()) {
            case ADMIN -> true;
            case ETUDIANT -> Objects.equals(etudiant.getId(), moi.getId());
            case ENSEIGNANT -> encadrant != null && Objects.equals(encadrant.getId(), moi.getId());
        };
        if (!autorise) {
            throw new AccesRefuseException("Vous n'avez pas accès à ce stage");
        }
        return stage;
    }
}
