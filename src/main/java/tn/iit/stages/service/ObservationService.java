package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Observation;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/**
 * Observations et recommandations de l'encadrant. Un id inconnu lève {@link RessourceIntrouvableException}.
 * Hors d'un stage EN_COURS, toute modification lève {@link RegleMetierException}.
 */
public interface ObservationService {

    /**
     * @param reunionId réunion concernée, ou null
     * @throws AccesRefuseException si l'enseignant n'est pas l'encadrant de l'étudiant
     * @throws RegleMetierException si la réunion n'appartient pas à ce stage
     */
    Observation ajouter(Long stageId, Long enseignantId, Observation observation, Long reunionId);

    /**
     * Observations du stage, de la plus récente à la plus ancienne.
     *
     * @throws AccesRefuseException si l'utilisateur connecté n'a pas accès à ce stage
     */
    List<Observation> findByStage(Long stageId);

    /** @throws AccesRefuseException si l'enseignant n'est pas l'auteur de l'observation */
    void delete(Long id, Long enseignantId);
}
