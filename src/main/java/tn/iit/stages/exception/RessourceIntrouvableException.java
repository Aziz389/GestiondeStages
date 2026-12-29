package tn.iit.stages.exception;

/** L'objet demandé n'existe pas (404 côté REST). */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }

    /** Exemple : new RessourceIntrouvableException("Stage", 5L) donne « Stage introuvable (id = 5) ». */
    public RessourceIntrouvableException(String ressource, Long id) {
        this(ressource + " introuvable (id = " + id + ")");
    }
}
