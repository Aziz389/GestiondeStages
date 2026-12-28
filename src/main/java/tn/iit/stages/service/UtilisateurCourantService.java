package tn.iit.stages.service;

import tn.iit.stages.entity.Utilisateur;

/** Donne l'utilisateur connecté, lu depuis Spring Security (implémentation dans l'issue #6). */
public interface UtilisateurCourantService {

    Utilisateur getUtilisateurCourant();
}
