package tn.iit.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /** Utilisé pour la connexion. */
    Optional<Utilisateur> findByEmail(String email);
}
