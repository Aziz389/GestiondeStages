package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Reunion;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/**
 * Réunions de suivi. Un id inconnu lève {@link RessourceIntrouvableException}.
 * Les méthodes qui modifient une réunion lèvent {@link AccesRefuseException} si l'enseignant
 * n'est pas l'encadrant de l'étudiant, et {@link RegleMetierException} si le stage n'est pas EN_COURS
 * ou si une réunion existante n'est plus PLANIFIEE. findByStage et findById lèvent
 * {@link AccesRefuseException} si l'utilisateur connecté n'a pas accès au stage.
 */
public interface ReunionService {

    List<Reunion> findByStage(Long stageId);

    /** Prochaines réunions planifiées de l'enseignant, tous stages confondus. */
    List<Reunion> findAVenir(Long enseignantId);

    Reunion findById(Long id);

    Reunion planifier(Long stageId, Long enseignantId, Reunion reunion);

    /** Modifie la date, le lieu et l'ordre du jour. */
    Reunion update(Long id, Long enseignantId, Reunion reunion);

    Reunion marquerEffectuee(Long id, Long enseignantId, String compteRendu);

    Reunion annuler(Long id, Long enseignantId);
}
