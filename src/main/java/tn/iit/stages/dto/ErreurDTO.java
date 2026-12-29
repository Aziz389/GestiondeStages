package tn.iit.stages.dto;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * Format unique des erreurs de l'API.
 *
 * @param erreur code stable, pour le front (ex. VALIDATION)
 * @param message texte à afficher à l'utilisateur
 * @param champs nom du champ -> explication ; vide si l'erreur ne concerne pas un champ
 */
public record ErreurDTO(
        LocalDateTime timestamp,
        int status,
        String erreur,
        String message,
        Map<String, String> champs) {

    /** Crée une erreur datée de maintenant, à la seconde près. */
    public static ErreurDTO de(int status, String erreur, String message, Map<String, String> champs) {
        return new ErreurDTO(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), status, erreur, message, champs);
    }
}
