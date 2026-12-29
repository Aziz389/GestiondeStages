package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/** Gestion des étudiants. Un id inconnu lève {@link RessourceIntrouvableException}. */
public interface EtudiantService {

    List<Etudiant> findAll();

    Etudiant findById(Long id);

    /**
     * Crée le compte et hache le mot de passe reçu en clair. Le rôle est toujours ETUDIANT.
     *
     * @throws DoublonException si l'email ou le matricule est déjà utilisé
     * @throws RegleMetierException si le mot de passe est vide ou trop long
     */
    Etudiant create(Etudiant etudiant);

    /**
     * Sans nouveau mot de passe, l'ancien est gardé. L'encadrant et l'état du compte ne changent pas.
     *
     * @throws DoublonException si l'email ou le matricule est déjà utilisé par un autre compte
     */
    Etudiant update(Long id, Etudiant etudiant);

    /** @throws RegleMetierException si l'étudiant a un stage */
    void delete(Long id);

    List<Etudiant> findByEncadrant(Long enseignantId);

    /** Étudiants qui n'ont pas encore d'encadrant. */
    List<Etudiant> findNonAffectes();

    Etudiant affecterEncadrant(Long etudiantId, Long enseignantId);
}
