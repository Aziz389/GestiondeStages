package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/**
 * Ce que l'étudiant déclare sur son propre stage.
 * Déclarer ou déposer lève {@link RessourceIntrouvableException} si l'étudiant n'a pas de stage, et
 * {@link RegleMetierException} si le stage n'est pas EN_COURS ou si l'étape n'est pas dans ce stage.
 * Les lectures lèvent {@link AccesRefuseException} si l'utilisateur connecté n'a pas accès au stage.
 */
public interface SuiviEtudiantService {

    /**
     * @param etapeId étape concernée, ou null
     * @throws RegleMetierException si le pourcentage n'est pas entre 0 et 100 ou baisse
     *         par rapport au dernier déclaré
     */
    Avancement declarerAvancement(Long etudiantId, Avancement avancement, Long etapeId);

    /** Avancements du stage, du plus récent au plus ancien. */
    List<Avancement> findAvancements(Long stageId);

    /**
     * @param etapeId étape concernée, ou null
     * @throws RegleMetierException si le lien n'est pas une URL http ou https valide
     */
    Livrable deposerLivrable(Long etudiantId, Livrable livrable, Long etapeId);

    /** Livrables du stage, du plus récent au plus ancien. */
    List<Livrable> findLivrables(Long stageId);
}
