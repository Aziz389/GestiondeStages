package tn.iit.stages.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Écrit les refus de Spring Security sur l'API, au format d'erreur du contrat
 * (timestamp, status, erreur, message, champs).
 */
@Component
@RequiredArgsConstructor
public class ErreursSecuriteApi implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper json;

    /** 401 : pas connecté, ou identifiants refusés par POST /api/auth/login. */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException {
        // Même message pour un compte inconnu, désactivé ou un mauvais mot de passe :
        // on ne révèle pas quels emails existent.
        if (exception instanceof BadCredentialsException || exception instanceof AccountStatusException) {
            ecrire(response, HttpStatus.UNAUTHORIZED, "IDENTIFIANTS_INVALIDES", "Email ou mot de passe incorrect");
        } else {
            ecrire(response, HttpStatus.UNAUTHORIZED, "NON_CONNECTE", "Vous devez être connecté");
        }
    }

    /** 403 : connecté, mais avec un rôle qui n'a pas accès à cette route. */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        ecrire(response, HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Votre compte n'a pas accès à cette ressource");
    }

    private void ecrire(HttpServletResponse response, HttpStatus statut, String erreur, String message)
            throws IOException {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("timestamp", LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        corps.put("status", statut.value());
        corps.put("erreur", erreur);
        corps.put("message", message);
        corps.put("champs", Map.of());

        response.setStatus(statut.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        json.writeValue(response.getWriter(), corps);
    }
}
