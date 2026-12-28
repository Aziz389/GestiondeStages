package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/** Gestion des enseignants. Un id inconnu lève {@link RessourceIntrouvableException}. */
public interface EnseignantService {

    List<Enseignant> findAll();

    Enseignant findById(Long id);

    /**
     * Crée le compte et hache le mot de passe reçu en clair.
     *
     * @throws DoublonException si l'email est déjà utilisé
     */
    Enseignant create(Enseignant enseignant);

    /** @throws DoublonException si l'email est déjà utilisé par un autre compte */
    Enseignant update(Long id, Enseignant enseignant);

    /** @throws RegleMetierException si l'enseignant encadre encore des étudiants */
    void delete(Long id);
}
