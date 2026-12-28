package tn.iit.stages.service.impl;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.UtilisateurCourantService;

/** Qui peut lire et modifier un stage (règles 1 et 2), partagé par tous les services de suivi. */
@Component
@RequiredArgsConstructor
class ReglesStage {

    private final StageRepository stages;
    private final UtilisateurCourantService utilisateurCourant;

    Stage trouver(Long stageId) {
        return stages.findById(stageId)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage", stageId));
    }

    /** Trouve un stage que l'utilisateur connecté a le droit de voir. */
    Stage lire(Long stageId) {
        return verifierLecture(trouver(stageId));
    }

    /** L'administrateur voit tout, l'enseignant ses étudiants, l'étudiant son propre stage. */
    Stage verifierLecture(Stage stage) {
        Utilisateur lecteur = utilisateurCourant.getUtilisateurCourant();
        boolean autorise = switch (lecteur.getRole()) {
            case ADMIN -> true;
            case ENSEIGNANT -> estEncadrePar(stage, lecteur.getId());
            case ETUDIANT -> stage.getEtudiant().getId().equals(lecteur.getId());
        };
        if (!autorise) {
            throw new AccesRefuseException("Ce stage n'est pas le vôtre");
        }
        return stage;
    }

    /** À appeler avant toute action de l'encadrant sur le suivi. */
    static void verifierEncadrant(Stage stage, Long enseignantId) {
        if (!estEncadrePar(stage, enseignantId)) {
            throw new AccesRefuseException("Vous n'êtes pas l'encadrant de cet étudiant");
        }
        verifierEnCours(stage);
    }

    /** À appeler avant toute action de l'étudiant sur le suivi. */
    static void verifierEtudiant(Stage stage, Long etudiantId) {
        if (!stage.getEtudiant().getId().equals(etudiantId)) {
            throw new AccesRefuseException("Ce stage n'est pas le vôtre");
        }
        verifierEnCours(stage);
    }

    /** Avant le démarrage et après la fin (ou l'annulation), le suivi est en lecture seule. */
    static void verifierEnCours(Stage stage) {
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException("Le suivi n'est modifiable que pendant un stage en cours");
        }
    }

    private static boolean estEncadrePar(Stage stage, Long enseignantId) {
        Enseignant encadrant = stage.getEtudiant().getEncadrant();
        return encadrant != null && encadrant.getId().equals(enseignantId);
    }
}
