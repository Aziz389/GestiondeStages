package tn.iit.stages.service;

import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.AccesRefuseException;

/** Donne l'utilisateur connecté, lu depuis Spring Security. */
public interface UtilisateurCourantService {

    /**
     * @return un Admin, un Enseignant ou un Etudiant selon le compte
     * @throws AccesRefuseException si personne n'est connecté ou si le compte n'est plus actif
     */
    Utilisateur getUtilisateurCourant();
}
