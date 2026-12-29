package tn.iit.stages.api;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.LoginRequest;
import tn.iit.stages.dto.UtilisateurDTO;
import tn.iit.stages.mapper.UtilisateurMapper;
import tn.iit.stages.service.UtilisateurCourantService;

/** Connexion du front : le navigateur reçoit un cookie de session, renvoyé à chaque appel. */
@Tag(name = "Connexion")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextes;
    private final UtilisateurCourantService utilisateurCourant;
    private final UtilisateurMapper utilisateurMapper;

    /** Identifiants refusés : authenticate() lève une exception, que ErreursSecuriteApi change en 401. */
    @PostMapping("/login")
    public UtilisateurDTO connecter(@Valid @RequestBody LoginRequest requete,
            HttpServletRequest request, HttpServletResponse response) {
        Authentication connecte = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(requete.email().strip(), requete.motDePasse()));

        // Nouvel identifiant de session : celui d'avant la connexion, peut-être connu d'un autre, ne sert plus.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext contexte = SecurityContextHolder.createEmptyContext();
        contexte.setAuthentication(connecte);
        SecurityContextHolder.setContext(contexte);
        contextes.saveContext(contexte, request, response);
        return moi();
    }

    /** Détruit la session sur le serveur : l'ancien cookie ne donne plus accès à rien. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deconnecter(Authentication connecte, HttpServletRequest request, HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, connecte);
    }

    @GetMapping("/me")
    public UtilisateurDTO moi() {
        return utilisateurMapper.toDto(utilisateurCourant.getUtilisateurCourant());
    }
}
