package tn.iit.stages.config;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;

/**
 * Charge le compte au moment de la connexion, à partir de son email ou de son identifiant :
 * la partie de l'email avant le @ (« karim.ens » pour « karim.ens@stages.test »).
 */
@Component
@RequiredArgsConstructor
public class CompteDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    @Override
    public UserDetails loadUserByUsername(String saisie) {
        return trouver(saisie)
                // L'email de la base, pas celui saisi : MySQL ne distingue pas les majuscules.
                .map(u -> User.withUsername(u.getEmail())
                        .password(u.getMotDePasse())
                        .roles(u.getRole().name())
                        .disabled(!u.isActif())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
    }

    private Optional<Utilisateur> trouver(String saisie) {
        if (saisie.contains("@")) {
            return utilisateurs.findByEmail(saisie);
        }
        // Deux comptes peuvent avoir le même identifiant (sami@a.tn et sami@b.tn) :
        // on ne choisit pas à leur place, il faut alors l'email complet.
        List<Utilisateur> comptes = utilisateurs.findByEmailStartingWithIgnoreCase(saisie + "@");
        return comptes.size() == 1 ? Optional.of(comptes.getFirst()) : Optional.empty();
    }
}
