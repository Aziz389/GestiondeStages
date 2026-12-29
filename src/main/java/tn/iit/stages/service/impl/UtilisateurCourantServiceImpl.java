package tn.iit.stages.service.impl;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.UtilisateurCourantService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtilisateurCourantServiceImpl implements UtilisateurCourantService {

    private final UtilisateurRepository utilisateurs;

    /** Relu en base à chaque appel : un compte désactivé pendant sa session est refusé tout de suite. */
    @Override
    public Utilisateur getUtilisateurCourant() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getName)
                .flatMap(utilisateurs::findByEmail)
                .filter(Utilisateur::isActif)
                .orElseThrow(() -> new AccesRefuseException("Aucun compte actif n'est connecté"));
    }
}
