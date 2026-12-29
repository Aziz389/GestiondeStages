package tn.iit.stages.exception;

/** Un enseignant ou un étudiant agit sur un stage qui n'est pas le sien (403 côté REST). */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
