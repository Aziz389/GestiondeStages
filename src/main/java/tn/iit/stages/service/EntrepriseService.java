package tn.iit.stages.service;

import java.util.List;

import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/** Gestion des entreprises d'accueil. Un id inconnu lève {@link RessourceIntrouvableException}. */
public interface EntrepriseService {

    List<Entreprise> findAll();

    /** Entreprises dont le nom contient le texte, sans tenir compte des majuscules. */
    List<Entreprise> search(String nom);

    Entreprise findById(Long id);

    Entreprise create(Entreprise entreprise);

    Entreprise update(Long id, Entreprise entreprise);

    /** @throws RegleMetierException si l'entreprise a des stages */
    void delete(Long id);
}
