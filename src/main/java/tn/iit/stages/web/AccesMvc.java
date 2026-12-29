package tn.iit.stages.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tn.iit.stages.entity.Role;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.service.UtilisateurCourantService;

@Component
@RequiredArgsConstructor
class AccesMvc {
    private final UtilisateurCourantService courant;

    long verifier(Role role, Long id) {
        try {
            var compte = courant.getUtilisateurCourant();
            if (compte.getRole() == role && (id == null || id.equals(compte.getId())))
                return compte.getId();
        } catch (AccesRefuseException ex) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, null, ex);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
