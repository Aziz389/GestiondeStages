package tn.iit.stages.service.impl;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.repository.UtilisateurRepository;

/** Ce qui est commun aux comptes étudiants et enseignants : email unique et mot de passe haché. */
@Component
@RequiredArgsConstructor
class Comptes {

    /** BCrypt ne lit pas plus de 72 octets. */
    private static final int TAILLE_MAX = 72;

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;

    /** Prépare un nouveau compte. Le rôle est imposé ici, jamais choisi par le client. */
    void preparer(Utilisateur compte, Role role) {
        verifierEmail(compte.getEmail(), null);
        if (estVide(compte.getMotDePasse())) {
            throw new RegleMetierException("Le mot de passe est obligatoire");
        }
        compte.setId(null); // toujours une création, jamais l'écrasement d'un compte existant
        compte.setRole(role);
        compte.setMotDePasse(hacher(compte.getMotDePasse()));
    }

    /** Recopie les champs communs. Sans nouveau mot de passe, l'ancien est gardé. */
    void modifier(Utilisateur compte, Utilisateur saisie) {
        verifierEmail(saisie.getEmail(), compte.getId());
        if (!estVide(saisie.getMotDePasse())) {
            compte.setMotDePasse(hacher(saisie.getMotDePasse()));
        }
        compte.setNom(saisie.getNom());
        compte.setPrenom(saisie.getPrenom());
        compte.setEmail(saisie.getEmail());
    }

    private void verifierEmail(String email, Long idDuCompte) {
        utilisateurs.findByEmail(email)
                .filter(autre -> !autre.getId().equals(idDuCompte))
                .ifPresent(autre -> {
                    throw new DoublonException("L'email " + email + " est déjà utilisé");
                });
    }

    private String hacher(String motDePasse) {
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > TAILLE_MAX) {
            throw new RegleMetierException("Le mot de passe est trop long");
        }
        return encodeur.encode(motDePasse);
    }

    private static boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }
}
