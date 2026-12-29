package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/** Gestion des stages. Un id inconnu lève {@link RessourceIntrouvableException}. */
public interface StageService {

    List<Stage> findAll();

    Stage findById(Long id);

    /** @throws RessourceIntrouvableException si l'étudiant n'a pas de stage */
    Stage findByEtudiant(Long etudiantId);

    /** Stages des étudiants suivis par cet enseignant. */
    List<Stage> findByEncadrant(Long enseignantId);

    /**
     * Crée le stage et ses 4 étapes : Cahier des charges, Conception, Réalisation, Rapport final.
     *
     * @throws RegleMetierException si l'étudiant a déjà un stage ou si dateFin n'est pas après dateDebut
     */
    Stage create(Stage stage, Long etudiantId, Long entrepriseId);

    /** @throws RegleMetierException si dateFin n'est pas après dateDebut */
    Stage update(Long id, Stage stage);

    Stage changerStatut(Long id, StatutStage statut);

    /** Supprime aussi les étapes, avancements, livrables, réunions et observations du stage. */
    void delete(Long id);
}
