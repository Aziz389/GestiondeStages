package tn.iit.stages.api;

import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import tn.iit.stages.dto.ErreurDTO;

/**
 * Transforme les exceptions des contrôleurs REST en ErreurDTO.
 * Limité au paquetage api : les pages Thymeleaf gardent leurs propres pages d'erreur.
 *
 * À compléter avec les exceptions métier (404, 409, 403) quand l'issue #2 sera fusionnée.
 */
@RestControllerAdvice(basePackages = "tn.iit.stages.api")
public class GestionErreursApi {

    /** Une règle d'un ...Request n'est pas respectée. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> validation(MethodArgumentNotValidException exception) {
        Map<String, String> champs = new TreeMap<>();
        // Un champ peut violer plusieurs règles : on garde une seule erreur par champ,
        // en commençant par « vide / obligatoire » (NotBlank, NotNull), la plus utile.
        exception.getFieldErrors().stream()
                .sorted(Comparator.comparing((FieldError e) -> !String.valueOf(e.getCode()).startsWith("Not"))
                        .thenComparing(e -> String.valueOf(e.getCode())))
                .forEach(e -> champs.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "VALIDATION", "Certains champs sont invalides", champs);
    }

    /** JSON mal écrit, ou valeur impossible à convertir (date, statut inconnu...). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurDTO> requeteIllisible(HttpMessageNotReadableException exception) {
        if (exception.getCause() instanceof InvalidFormatException format && !format.getPath().isEmpty()) {
            String champ = format.getPath().getLast().getFieldName();
            if (champ != null) {
                return reponse(HttpStatus.BAD_REQUEST, "VALIDATION", "Certains champs sont invalides",
                        Map.of(champ, "a une valeur invalide"));
            }
        }
        return reponse(HttpStatus.BAD_REQUEST, "REQUETE_ILLISIBLE",
                "Les données envoyées ne sont pas lisibles", Map.of());
    }

    /** Mauvais type dans l'adresse, par exemple /api/stages/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurDTO> parametreInvalide(MethodArgumentTypeMismatchException exception) {
        return reponse(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                "Le paramètre « " + exception.getName() + " » est invalide", Map.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErreurDTO> parametreManquant(MissingServletRequestParameterException exception) {
        return reponse(HttpStatus.BAD_REQUEST, "PARAMETRE_MANQUANT",
                "Le paramètre « " + exception.getParameterName() + " » est obligatoire", Map.of());
    }

    private static ResponseEntity<ErreurDTO> reponse(
            HttpStatus statut, String erreur, String message, Map<String, String> champs) {
        return ResponseEntity.status(statut).body(ErreurDTO.de(statut.value(), erreur, message, champs));
    }
}
