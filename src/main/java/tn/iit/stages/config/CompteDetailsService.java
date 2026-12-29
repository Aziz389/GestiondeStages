package tn.iit.stages.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.repository.UtilisateurRepository;

/**
 * Charge le compte à partir de son email au moment de la connexion.
 * Pour les comptes de démonstration, l'identifiant suffit : « karim.ens » vaut « karim.ens@stages.test ».
 */
@Component
@RequiredArgsConstructor
public class CompteDetailsService implements UserDetailsService {

    private static final String DOMAINE = "@stages.test";

    private final UtilisateurRepository utilisateurs;

    @Override
    public UserDetails loadUserByUsername(String saisie) {
        String email = saisie.contains("@") ? saisie : saisie + DOMAINE;
        return utilisateurs.findByEmail(email)
                // L'email de la base, pas celui saisi : MySQL ne distingue pas les majuscules.
                .map(u -> User.withUsername(u.getEmail())
                        .password(u.getMotDePasse())
                        .roles(u.getRole().name())
                        .disabled(!u.isActif())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
    }
}
