package tn.iit.stages.exception;

/** Une règle métier n'est pas respectée, par exemple valider une étape non soumise (409 côté REST). */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
