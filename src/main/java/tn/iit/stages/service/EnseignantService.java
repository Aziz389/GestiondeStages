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
     * Crée le compte et hache le mot de passe reçu en clair. Le rôle est toujours ENSEIGNANT.
     *
     * @throws DoublonException si l'email est déjà utilisé
     * @throws RegleMetierException si le mot de passe est vide ou trop long
     */
    Enseignant create(Enseignant enseignant);

    /**
     * Sans nouveau mot de passe, l'ancien est gardé. L'état du compte ne change pas.
     *
     * @throws DoublonException si l'email est déjà utilisé par un autre compte
     */
    Enseignant update(Long id, Enseignant enseignant);

    /** @throws RegleMetierException s'il encadre encore des étudiants ou a écrit des observations */
    void delete(Long id);
}
