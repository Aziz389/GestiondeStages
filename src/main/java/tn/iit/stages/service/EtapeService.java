package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/**
 * Suivi des étapes d'un stage. Un id inconnu lève {@link RessourceIntrouvableException}.
 * Hors d'un stage EN_COURS, toute modification lève {@link RegleMetierException}.
 */
public interface EtapeService {

    /**
     * Étapes du stage, dans l'ordre.
     *
     * @throws AccesRefuseException si l'utilisateur connecté n'a pas accès à ce stage
     */
    List<EtapeStage> findByStage(Long stageId);

    /**
     * L'étudiant soumet une étape de son stage.
     *
     * @throws AccesRefuseException si l'étape n'appartient pas au stage de l'étudiant
     * @throws RegleMetierException si l'état de l'étape ne permet pas de la soumettre
     */
    EtapeStage soumettre(Long etapeId, Long etudiantId);

    /**
     * L'encadrant valide une étape. Quand toutes les étapes sont validées, le stage passe à TERMINE.
     *
     * @throws AccesRefuseException si l'enseignant n'est pas l'encadrant de l'étudiant
     * @throws RegleMetierException si l'étape n'est pas SOUMISE ou si la précédente n'est pas VALIDEE
     */
    EtapeStage valider(Long etapeId, Long enseignantId, String commentaire);

    /**
     * L'encadrant rejette une étape soumise ; l'étudiant pourra la soumettre à nouveau.
     *
     * @throws AccesRefuseException si l'enseignant n'est pas l'encadrant de l'étudiant
     * @throws RegleMetierException si l'étape n'est pas SOUMISE
     */
    EtapeStage rejeter(Long etapeId, Long enseignantId, String commentaire);
}
